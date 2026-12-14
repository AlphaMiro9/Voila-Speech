#!/usr/bin/env node
// Creates the delegate key that publishes releases on Zapstore from GitHub Actions. The secret part goes straight into
// the repository's secret ZAPSTORE_SIGN_WITH and is never shown or saved; only the public part (npub) is printed.
// For the developer to run once, see docs/stores.md. Running it again replaces the key.
import { createECDH } from 'node:crypto';
import { spawnSync } from 'node:child_process';
import { pathToFileURL } from 'node:url';

const REPOSITORY = 'AlphaMiro9/Voila-Speech';
const SECRET = 'ZAPSTORE_SIGN_WITH';

// bech32 (BIP-173), as Nostr writes keys (NIP-19)
export function bech32(prefix, bytes) {
  const alphabet = 'qpzry9x8gf2tvdw0s3jn54khce6mua7l';
  const words = [];
  let buffer = 0;
  let bits = 0;
  for (const byte of bytes) {
    buffer = (buffer << 8) | byte;
    bits += 8;
    while (bits >= 5) {
      bits -= 5;
      words.push((buffer >> bits) & 31);
    }
    buffer &= (1 << bits) - 1;
  }
  if (bits > 0) words.push((buffer << (5 - bits)) & 31);

  const letters = [...prefix].map((letter) => letter.charCodeAt(0));
  const checked = [...letters.map((l) => l >> 5), 0, ...letters.map((l) => l & 31), ...words, 0, 0, 0, 0, 0, 0];
  const generator = [0x3b6a57b2, 0x26508e6d, 0x1ea119fa, 0x3d4233dd, 0x2a1462b3];
  let sum = 1;
  for (const word of checked) {
    const top = sum >>> 25;
    sum = ((sum & 0x1ffffff) << 5) ^ word;
    generator.forEach((value, i) => { if ((top >> i) & 1) sum ^= value; });
  }
  sum ^= 1;
  const checksum = [5, 4, 3, 2, 1, 0].map((i) => (sum >>> (5 * i)) & 31);
  return `${prefix}1${[...words, ...checksum].map((word) => alphabet[word]).join('')}`;
}

// secret: 32 bytes, or nothing for a new random key
export function keyPair(secret) {
  const key = createECDH('secp256k1');
  if (secret) key.setPrivateKey(secret); else key.generateKeys();
  const bytes = Buffer.from(key.getPrivateKey('hex').padStart(64, '0'), 'hex');
  return { nsec: bech32('nsec', bytes), npub: bech32('npub', key.getPublicKey(null, 'compressed').subarray(1)) };
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  const { nsec, npub } = keyPair();
  const stored = spawnSync('gh', ['secret', 'set', SECRET, '-R', REPOSITORY], {
    input: nsec,
    stdio: ['pipe', 'inherit', 'inherit'],
  });
  if (stored.status !== 0) {
    console.error('The key was not stored. Is the GitHub CLI signed in (gh auth status)?');
    process.exit(1);
  }
  console.log(`\nStored in ${REPOSITORY} as ${SECRET}. Public key for the Zapstore wizard:\n\n${npub}\n`);
}
