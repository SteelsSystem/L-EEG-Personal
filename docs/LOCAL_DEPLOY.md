
## Build flavors (offline / LAN / online)

| Flavor | applicationId suffix | INTERNET | Runtime policy (`NetworkPolicy`) |
|---|---|---|---|
| `offline` | none | no | all network denied |
| `lan` | `.lan` | yes | http/https to loopback, RFC1918, `*.local` only |
| `online` | `.online` | yes | https to `discoveryprovider.audius.co` only |

Termux setup, once: `bash scripts/termux_setup_commands.sh`, then
`leeg-offline|leeg-lan|leeg-online [build|install|verify]`
(or `bash scripts/app.sh <flavor> <action>`).

Device restrictions on adb install: device API >= 24 and, if `LEEG_ALLOWED_SERIALS=a,b` is set, the serial must be listed. After every build `aapt2 dump permissions` must show INTERNET only for lan/online.

Caveat: the lan flavor permits cleartext at OS level (Android cannot express CIDR ranges); the LAN scope is enforced by `NetworkPolicy`. These flavors were not compiled in the authoring sandbox (no Android SDK).
