"""
OpenAI-compatible LLM client for Smart Logistics Platform.
Defaults to DeepSeek (https://api.deepseek.com/v1, deepseek-chat).
Supports runtime hot-reload from Admin panel (overrides env/.env) and graceful local fallback.
"""
from __future__ import annotations

import json
import os
import re
import time
from pathlib import Path
from typing import Any, Dict, List, Optional, Tuple

import httpx
from dotenv import load_dotenv

_ENV_PATH = Path(__file__).resolve().parent / ".env"
if _ENV_PATH.exists():
    load_dotenv(dotenv_path=_ENV_PATH, override=False)

_RUNTIME_CONFIG: Dict[str, Any] = {
    "configured": False,
    "enabled": True,
    "base_url": None,
    "model": None,
    "api_key": None,
}


def set_llm_config(
    enabled: bool = True,
    base_url: Optional[str] = None,
    model: Optional[str] = None,
    api_key: Optional[str] = None,
) -> Dict[str, Any]:
    _RUNTIME_CONFIG["configured"] = True
    _RUNTIME_CONFIG["enabled"] = bool(enabled)
    _RUNTIME_CONFIG["base_url"] = (base_url or "").strip().rstrip("/")
    _RUNTIME_CONFIG["model"] = (model or "").strip()
    _RUNTIME_CONFIG["api_key"] = (api_key or "").strip()
    k, u, m = get_llm_config()
    return {
        "enabled": bool(_RUNTIME_CONFIG["enabled"]),
        "base_url": u,
        "model": m,
        "has_api_key": bool(k),
    }


def is_llm_enabled() -> bool:
    if _RUNTIME_CONFIG["configured"]:
        return bool(_RUNTIME_CONFIG["enabled"])
    return True


def get_llm_config() -> Tuple[str, str, str]:
    if _RUNTIME_CONFIG["configured"]:
        api_key = str(_RUNTIME_CONFIG.get("api_key") or "").strip()
        base_url = str(_RUNTIME_CONFIG.get("base_url") or "https://api.deepseek.com/v1").strip().rstrip("/")
        model = str(_RUNTIME_CONFIG.get("model") or "deepseek-chat").strip()
        return api_key, base_url, model
    api_key = os.getenv("LLM_API_KEY", "").strip()
    base_url = os.getenv("LLM_BASE_URL", "https://api.deepseek.com/v1").strip().rstrip("/")
    model = os.getenv("LLM_MODEL", "deepseek-chat").strip()
    return api_key, base_url, model


def call_llm(
    messages: List[Dict[str, str]],
    temperature: float = 0.3,
    max_tokens: int = 1200,
    timeout_sec: float = 20.0,
) -> Tuple[Optional[str], bool, str, Optional[str]]:
    """
    Call OpenAI-compatible chat completions API (DeepSeek default).
    Returns: (content, used_llm, model_name, error_msg)
    """
    if not is_llm_enabled():
        _, _, model = get_llm_config()
        return None, False, model, "LLM disabled by admin"

    api_key, base_url, model = get_llm_config()
    if not api_key:
        return None, False, model, "LLM_API_KEY not configured"

    return _invoke_chat_completions(
        base_url=base_url,
        model=model,
        api_key=api_key,
        messages=messages,
        temperature=temperature,
        max_tokens=max_tokens,
        timeout_sec=timeout_sec,
    )


def _invoke_chat_completions(
    base_url: str,
    model: str,
    api_key: str,
    messages: List[Dict[str, str]],
    temperature: float = 0.3,
    max_tokens: int = 1200,
    timeout_sec: float = 20.0,
) -> Tuple[Optional[str], bool, str, Optional[str]]:
    url = f"{base_url.rstrip('/')}/chat/completions"
    headers = {
        "Authorization": f"Bearer {api_key}",
        "Content-Type": "application/json",
    }
    payload: Dict[str, Any] = {
        "model": model,
        "messages": messages,
        "temperature": temperature,
        "max_tokens": max_tokens,
    }
    # Xiaomi MiMo V2.5/V2.6 enables deep thinking by default, which consumes small max_tokens
    # in reasoning_content and leaves content empty; disable thinking for fast direct replies.
    if "xiaomimimo.com" in base_url.lower() or "mimo" in model.lower():
        payload["thinking"] = {"type": "disabled"}

    try:
        with httpx.Client(timeout=timeout_sec) as client:
            resp = client.post(url, headers=headers, json=payload)
            if resp.status_code != 200:
                return None, False, model, f"HTTP {resp.status_code}: {resp.text[:240]}"
            data = resp.json()
            choices = data.get("choices") or []
            if not choices:
                return None, False, model, "接口返回内容为空（choices 为空）"
            msg = choices[0].get("message") or {}
            content = (msg.get("content") or "").strip()
            if not content:
                reasoning = (msg.get("reasoning_content") or "").strip()
                if reasoning:
                    content = reasoning
                else:
                    return None, False, model, "接口返回文本为空"
            return content, True, data.get("model", model), None
    except Exception as exc:
        return None, False, model, str(exc)


def test_llm_connection(
    base_url: Optional[str] = None,
    model: Optional[str] = None,
    api_key: Optional[str] = None,
) -> Dict[str, Any]:
    cur_key, cur_url, cur_model = get_llm_config()
    use_url = (base_url or "").strip().rstrip("/") or cur_url
    use_model = (model or "").strip() or cur_model
    use_key = (api_key or "").strip() or cur_key
    if not use_url or not use_model:
        return {"ok": False, "message": "请先填写接口地址与模型名称"}
    if not use_key:
        return {"ok": False, "message": "请先填写 API 密钥"}

    t0 = time.perf_counter()
    content, ok, actual_model, err = _invoke_chat_completions(
        base_url=use_url,
        model=use_model,
        api_key=use_key,
        messages=[{"role": "user", "content": "请仅回复：连接正常"}],
        temperature=0.0,
        max_tokens=256,
        timeout_sec=20.0,
    )
    latency_ms = int((time.perf_counter() - t0) * 1000)
    if ok:
        return {
            "ok": True,
            "latency_ms": latency_ms,
            "model": actual_model,
            "reply": content,
            "message": f"连通成功（耗时 {latency_ms} ms，模型：{actual_model}）",
        }
    return {
        "ok": False,
        "latency_ms": latency_ms,
        "model": use_model,
        "message": f"连接失败：{err or '未知错误'}",
    }


def extract_json_object(text: str) -> Optional[Dict[str, Any]]:
    if not text:
        return None
    cleaned = text.strip()
    fence = re.search(r"```(?:json)?\s*(\{.*?\})\s*```", cleaned, flags=re.DOTALL)
    if fence:
        cleaned = fence.group(1)
    else:
        start = cleaned.find("{")
        end = cleaned.rfind("}")
        if start != -1 and end != -1 and end > start:
            cleaned = cleaned[start : end + 1]
    try:
        obj = json.loads(cleaned)
        return obj if isinstance(obj, dict) else None
    except Exception:
        return None
