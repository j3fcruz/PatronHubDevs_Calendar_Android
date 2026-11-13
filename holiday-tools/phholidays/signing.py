"""Ed25519 key handling, signing and verification. Private keys never live inside a source project (git/Gradle/Python)."""
from __future__ import annotations

import base64
import os
from pathlib import Path

from cryptography.exceptions import InvalidSignature
from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.primitives.asymmetric.ed25519 import Ed25519PrivateKey, Ed25519PublicKey

from .canonical import sha256_hex


class KeyError_(Exception):
    pass


def key_id(public_raw: bytes) -> str:
    return sha256_hex(public_raw)[:16]


def public_raw(priv: Ed25519PrivateKey) -> bytes:
    return priv.public_key().public_bytes(serialization.Encoding.Raw, serialization.PublicFormat.Raw)


_PROJECT_MARKERS = (".git", "settings.gradle.kts", "build.gradle.kts", "pyproject.toml")


def _inside_project(path: Path) -> bool:
    """True if any parent directory looks like a source project (git repo, Gradle or Python project)."""
    for parent in [Path(path).resolve().parent, *Path(path).resolve().parent.parents]:
        if any((parent / m).exists() for m in _PROJECT_MARKERS):
            return True
    return False


def generate_keypair(private_path: Path, passphrase: bytes | None = None) -> tuple[bytes, str]:
    """Creates the private key file (0600). Returns (public_raw, key_id). Refuses repo paths."""
    private_path = Path(private_path)
    if _inside_project(private_path):
        raise KeyError_(f"refusing to write a private key inside a source project (git/Gradle/Python): {private_path}")
    if private_path.exists():
        raise KeyError_(f"refusing to overwrite existing file: {private_path}")
    priv = Ed25519PrivateKey.generate()
    enc = (serialization.BestAvailableEncryption(passphrase) if passphrase
           else serialization.NoEncryption())
    pem = priv.private_bytes(serialization.Encoding.PEM, serialization.PrivateFormat.PKCS8, enc)
    private_path.parent.mkdir(parents=True, exist_ok=True)
    fd = os.open(private_path, os.O_WRONLY | os.O_CREAT | os.O_EXCL, 0o600)
    with os.fdopen(fd, "wb") as f:
        f.write(pem)
    pub = public_raw(priv)
    return pub, key_id(pub)


def load_private(path: Path, passphrase: bytes | None = None) -> Ed25519PrivateKey:
    key = serialization.load_pem_private_key(Path(path).read_bytes(), password=passphrase)
    if not isinstance(key, Ed25519PrivateKey):
        raise KeyError_("not an Ed25519 private key")
    return key


def sign(data: bytes, priv: Ed25519PrivateKey) -> bytes:
    return priv.sign(data)


def verify(data: bytes, signature: bytes, public_key_raw: bytes) -> bool:
    try:
        Ed25519PublicKey.from_public_bytes(public_key_raw).verify(signature, data)
        return True
    except (InvalidSignature, ValueError):
        return False


def encode_signature(sig: bytes) -> str:
    return base64.b64encode(sig).decode("ascii") + "\n"


def decode_signature(text: str) -> bytes:
    raw = base64.b64decode(text.strip(), validate=True)
    if len(raw) != 64:
        raise ValueError("Ed25519 signature must be 64 bytes")
    return raw


def public_key_line(public_key_raw: bytes) -> str:
    """Format the Android app reads: '<keyId> <64 hex chars>' per line."""
    return f"{key_id(public_key_raw)} {public_key_raw.hex()}\n"


def parse_public_key_file(text: str) -> dict[str, bytes]:
    keys = {}
    for line in text.splitlines():
        line = line.strip()
        if not line or line.startswith("#"):
            continue
        kid, hexkey = line.split()
        raw = bytes.fromhex(hexkey)
        if len(raw) != 32 or key_id(raw) != kid:
            raise ValueError(f"bad public key entry {kid}")
        keys[kid] = raw
    return keys
