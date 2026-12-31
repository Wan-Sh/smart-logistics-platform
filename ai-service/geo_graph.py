"""
34-city China logistics hub graph with real coordinates, regions, highway edges,
and A* shortest-path algorithm.
"""
from __future__ import annotations

import heapq
import math
from typing import Dict, List, Tuple, Optional

# 34 major Chinese logistics hub cities: (lon, lat, region)
CITIES: Dict[str, Tuple[float, float, str]] = {
    # 华北 (5)
    "北京": (116.4074, 39.9042, "华北"),
    "天津": (117.2010, 39.0842, "华北"),
    "石家庄": (114.5149, 38.0428, "华北"),
    "太原": (112.5489, 37.8706, "华北"),
    "呼和浩特": (111.7492, 40.8426, "华北"),
    # 东北 (4)
    "沈阳": (123.4315, 41.8057, "东北"),
    "大连": (121.6147, 38.9140, "东北"),
    "长春": (125.3235, 43.8171, "东北"),
    "哈尔滨": (126.5349, 45.8038, "东北"),
    # 华东 (11)
    "上海": (121.4737, 31.2304, "华东"),
    "南京": (118.7969, 32.0603, "华东"),
    "苏州": (120.5853, 31.2989, "华东"),
    "杭州": (120.1551, 30.2741, "华东"),
    "宁波": (121.5440, 29.8683, "华东"),
    "合肥": (117.2272, 31.8206, "华东"),
    "福州": (119.2965, 26.0745, "华东"),
    "厦门": (118.0894, 24.4798, "华东"),
    "南昌": (115.8582, 28.6829, "华东"),
    "济南": (117.1205, 36.6519, "华东"),
    "青岛": (120.3826, 36.0671, "华东"),
    # 华中 (3)
    "郑州": (113.6254, 34.7466, "华中"),
    "武汉": (114.3054, 30.5931, "华中"),
    "长沙": (112.9388, 28.2282, "华中"),
    # 华南 (4)
    "广州": (113.2644, 23.1291, "华南"),
    "深圳": (114.0579, 22.5431, "华南"),
    "南宁": (108.3665, 22.8170, "华南"),
    "海口": (110.3492, 20.0174, "华南"),
    # 西南 (4)
    "重庆": (106.5516, 29.5630, "西南"),
    "成都": (104.0665, 30.5728, "西南"),
    "贵阳": (106.6302, 26.6477, "西南"),
    "昆明": (102.8329, 24.8801, "西南"),
    # 西北 (3)
    "西安": (108.9398, 34.3416, "西北"),
    "兰州": (103.8343, 36.0611, "西北"),
    "乌鲁木齐": (87.6168, 43.8256, "西北"),
}

REGIONS: List[str] = ["华北", "东北", "华东", "华中", "华南", "西南", "西北"]

# Major national expressway connections between logistics hubs (undirected)
HIGHWAY_EDGES: List[Tuple[str, str]] = [
    # 华北-东北走廊 (G1京哈, G2京沪, G4京港澳, G5京昆, G6京藏)
    ("北京", "天津"),
    ("北京", "石家庄"),
    ("北京", "呼和浩特"),
    ("北京", "沈阳"),
    ("天津", "济南"),
    ("天津", "石家庄"),
    ("石家庄", "太原"),
    ("石家庄", "济南"),
    ("石家庄", "郑州"),
    ("太原", "呼和浩特"),
    ("太原", "郑州"),
    ("太原", "西安"),
    ("呼和浩特", "兰州"),
    ("沈阳", "大连"),
    ("沈阳", "长春"),
    ("长春", "哈尔滨"),
    # 华东走廊 (G2京沪, G15沈海, G25长深, G40沪陕, G42沪蓉, G60沪昆)
    ("济南", "青岛"),
    ("济南", "郑州"),
    ("济南", "南京"),
    ("济南", "合肥"),
    ("青岛", "南京"),
    ("南京", "苏州"),
    ("南京", "上海"),
    ("南京", "杭州"),
    ("南京", "合肥"),
    ("苏州", "上海"),
    ("苏州", "杭州"),
    ("上海", "杭州"),
    ("上海", "宁波"),
    ("杭州", "宁波"),
    ("杭州", "南昌"),
    ("杭州", "福州"),
    ("宁波", "福州"),
    ("合肥", "武汉"),
    ("合肥", "郑州"),
    ("合肥", "南昌"),
    ("福州", "厦门"),
    ("福州", "南昌"),
    ("厦门", "广州"),
    ("厦门", "南昌"),
    ("南昌", "武汉"),
    ("南昌", "长沙"),
    ("南昌", "广州"),
    # 华中-华南走廊 (G4京港澳, G45大广, G55二广, G72泉南)
    ("郑州", "武汉"),
    ("郑州", "西安"),
    ("武汉", "长沙"),
    ("武汉", "重庆"),
    ("武汉", "西安"),
    ("长沙", "广州"),
    ("长沙", "贵阳"),
    ("长沙", "南宁"),
    ("广州", "深圳"),
    ("广州", "南宁"),
    ("广州", "海口"),
    ("南宁", "海口"),
    ("南宁", "贵阳"),
    ("南宁", "昆明"),
    # 西南-西北走廊 (G5京昆, G30连霍, G50沪渝, G75兰海, G85银昆)
    ("重庆", "成都"),
    ("重庆", "贵阳"),
    ("重庆", "西安"),
    ("成都", "西安"),
    ("成都", "贵阳"),
    ("成都", "昆明"),
    ("成都", "兰州"),
    ("贵阳", "昆明"),
    ("西安", "兰州"),
    ("兰州", "乌鲁木齐"),
]

ROAD_TORTUOSITY = 1.18


def haversine_km(lon1: float, lat1: float, lon2: float, lat2: float) -> float:
    """Great-circle distance in km between two WGS-84 coordinates."""
    r = 6371.0
    phi1, phi2 = math.radians(lat1), math.radians(lat2)
    dphi = math.radians(lat2 - lat1)
    dlam = math.radians(lon2 - lon1)
    a = math.sin(dphi / 2.0) ** 2 + math.cos(phi1) * math.cos(phi2) * math.sin(dlam / 2.0) ** 2
    return 2.0 * r * math.atan2(math.sqrt(a), math.sqrt(1.0 - a))


def _build_adjacency() -> Dict[str, List[Tuple[str, float]]]:
    adj: Dict[str, List[Tuple[str, float]]] = {c: [] for c in CITIES}
    for u, v in HIGHWAY_EDGES:
        if u not in CITIES or v not in CITIES:
            continue
        lon1, lat1, _ = CITIES[u]
        lon2, lat2, _ = CITIES[v]
        dist = round(haversine_km(lon1, lat1, lon2, lat2) * ROAD_TORTUOSITY, 1)
        adj[u].append((v, dist))
        adj[v].append((u, dist))
    return adj


ADJACENCY: Dict[str, List[Tuple[str, float]]] = _build_adjacency()


def normalize_city(name: Optional[str], default: str = "上海") -> str:
    """Normalize user-supplied city names (strip 市/省, partial match)."""
    if not name:
        return default
    s = str(name).strip()
    if s in CITIES:
        return s
    cleaned = s.replace("市", "").replace("省", "").replace("自治区", "").strip()
    if cleaned in CITIES:
        return cleaned
    for c in CITIES:
        if c in cleaned or cleaned in c:
            return c
    return default


def get_city_region(city: str) -> str:
    c = normalize_city(city)
    return CITIES[c][2]


def get_city_coords(city: str) -> Tuple[float, float]:
    c = normalize_city(city)
    return CITIES[c][0], CITIES[c][1]


def direct_highway_km(origin: str, dest: str) -> float:
    o = normalize_city(origin, "北京")
    d = normalize_city(dest, "上海")
    if o == d:
        return 35.0  # intra-city delivery
    lon1, lat1, _ = CITIES[o]
    lon2, lat2, _ = CITIES[d]
    return round(haversine_km(lon1, lat1, lon2, lat2) * ROAD_TORTUOSITY, 1)


def astar_shortest_path(origin: str, dest: str) -> Tuple[List[str], List[Dict[str, object]], float]:
    """
    A* shortest path on the 34-city China logistics highway graph.
    Heuristic: haversine_km(node, goal) (admissible because road distance >= straight-line distance).
    Returns: (path_cities, coords_list, total_distance_km)
    """
    start = normalize_city(origin, "北京")
    goal = normalize_city(dest, "上海")

    if start == goal:
        lon, lat, _ = CITIES[start]
        return [start], [{"city": start, "lon": lon, "lat": lat}], 35.0

    goal_lon, goal_lat, _ = CITIES[goal]

    def heuristic(city: str) -> float:
        lon, lat, _ = CITIES[city]
        return haversine_km(lon, lat, goal_lon, goal_lat)

    open_heap: List[Tuple[float, float, str]] = [(heuristic(start), 0.0, start)]
    came_from: Dict[str, Optional[str]] = {start: None}
    g_score: Dict[str, float] = {start: 0.0}
    closed = set()

    while open_heap:
        _, current_g, current = heapq.heappop(open_heap)
        if current in closed:
            continue
        if current == goal:
            path: List[str] = []
            node: Optional[str] = current
            while node is not None:
                path.append(node)
                node = came_from[node]
            path.reverse()
            coords = [
                {"city": c, "lon": CITIES[c][0], "lat": CITIES[c][1]}
                for c in path
            ]
            return path, coords, round(current_g, 1)

        closed.add(current)
        for neighbor, weight in ADJACENCY.get(current, []):
            if neighbor in closed:
                continue
            tentative_g = current_g + weight
            if tentative_g < g_score.get(neighbor, float("inf")):
                g_score[neighbor] = tentative_g
                came_from[neighbor] = current
                f_val = tentative_g + heuristic(neighbor)
                heapq.heappush(open_heap, (f_val, tentative_g, neighbor))

    # Fallback (should never happen since graph is connected)
    dist = direct_highway_km(start, goal)
    path = [start, goal]
    coords = [
        {"city": start, "lon": CITIES[start][0], "lat": CITIES[start][1]},
        {"city": goal, "lon": CITIES[goal][0], "lat": CITIES[goal][1]},
    ]
    return path, coords, dist
