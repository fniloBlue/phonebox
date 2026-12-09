# PhoneBox handoff for Windows

**Updated:** 2026-12-09

**Purpose:** Continue this PhoneBox fork from a new Codex chat on the Windows computer.

## Project and Git state

- Original project: `ersinkoc/phonebox` (`upstream`).
- Personal fork: `fniloBlue/phonebox` (`origin`). Do not create issues, pull requests, or releases in the original project.
- Working branch: `feat/copilot-vscode-phone-approvals`.
- Implementation commit before this handoff: `23cf7e0f` (`feat: integrate PhoneBox 0.11.0 updates`). This note is committed separately after it.
- Official tag `v0.11.0` has been merged into the branch. The local candidate is now `0.11.1`.
- No GitHub release has been created. The fork currently has no releases.
- Do not publish a release or change signing secrets without Francisco's explicit approval.

On Windows, clone the branch:

```powershell
git clone --branch feat/copilot-vscode-phone-approvals git@github.com:fniloBlue/phonebox.git
cd phonebox
```

If it is already cloned:

```powershell
git fetch origin
git switch feat/copilot-vscode-phone-approvals
git pull --ff-only
```

The current Codex conversation is local to the Mac. Start a new Codex chat on Windows, read this document, and continue from the branch above.

## Product goal

Develop the personal PhoneBox fork locally, based on the public upstream project, to use an old Android phone as a companion for coding-agent work. The phone should surface agent requests that need the user's attention, accept replies where supported, and show quota and host health information.

The fork is intended for personal use across the Mac and Windows computers. The original `ersinkoc/phonebox` repository must not receive our issues, pull requests, or releases.

## Work included in this branch

### VS Code GitHub Copilot

- Added a VS Code Copilot bridge and PhoneBox notification/quota integration.
- Supported hook commands in `docs/copilot-cli-bridge.py`:
  - `working-vscode`
  - `attention-vscode --notify`
  - `reply-vscode`
- PhoneBox reports work status, can alert for supported permission/elicitation events, and can offer an optional reply card after a top-level turn.
- VS Code remains the authority for tool permissions. The integration does not add a `preToolUse` hook or gate commands. VS Code's selected mode, such as **Allow all**, continues to govern execution.
- Subagent `agentStop` events are filtered so worker completions do not each create a finished/reply card. The optional reply card is for the top-level turn.
- Copilot quota comes through CodexBar when it is installed, signed in to Copilot on the same host, and enabled in PhoneBox settings.
- Setup and behavior are documented in `docs/COPILOT-VSCODE.md`.
- A blocking VS Code **scope decision** was observed without a PhoneBox card. The cause is unconfirmed; determine whether VS Code emits a supported hook event for it before implementing a response. Details are in `docs/COPILOT-VSCODE-ISSUES.md`.

### Android screen standby

- The Android app now defaults to data-based standby with a 300-second grace period. If the PhoneBox agent stops answering, the APK waits five minutes, then releases `FLAG_KEEP_SCREEN_ON`.
- A live agent can override the APK defaults with its saved display settings.
- The source agent also includes a configurable lock-state grace period before sleeping the phone when macOS locks.
- Android controls the actual display timeout. A regular app cannot force the physical display off, so after PhoneBox releases the keep-awake flag, the phone sleeps according to Android's own screen-off timeout. This can be later than five minutes.

### Version and failed-update handling

- Version was bumped from upstream `0.11.0` to local candidate `0.11.1`.
- Android metadata is `versionName = 0.11.1`, `versionCode = 76`.
- The agent now tracks reported Android versions per device and clears a stale failed-install status when that same device later reports a sufficiently new version.
- `CHANGELOG.md` has a `0.11.1` entry.

## Current Mac and Galaxy state

### Android phone

- Device: Samsung Galaxy S9, model `SM-G9600`.
- PhoneBox APK installed: **0.11.1**, version code **76**.
- The APK was built and signed with the Mac's local Android debug keystore. Do not assume a Windows debug build can update it in place: Windows will normally have a different debug key.
- The prior `0.11.0` app was uninstalled because its signing key differed. Uninstalling cleared the app's local data. The PhoneBox Mac agent re-synced the dashboard, which was visually checked (Spotify, CPU, GPU, RAM, network, Recoleta weather).
- The panel was confirmed awake and connected after reinstall.

### Mac PhoneBox agent

- The installed/running Mac agent is still **0.11.0**, from the official signed package. It was not replaced with our locally built `0.11.1` agent, because its macOS signature differs from the installed one and replacing it can reset macOS privacy permissions such as Accessibility.
- The local source branch is `0.11.1`; the installed Mac runtime is not yet built from that source.
- The agent had stopped, which caused the phone's **Computer not connected** message. Opening the installed `PhoneBoxAgent` with macOS `open` restarted it; the phone then showed the Mac connected over USB.
- Current Mac config (values only; no secrets are recorded here):
  - `display.standby = data`
  - `display.standbyGraceSec = 300`
  - `display.followComputerLock = true`
  - `lan.enabled = true`, port `8766`
  - `updates.auto = false`
  - `updates.repo = ersinkoc/phonebox`
- Automatic updates are disabled because the upstream APK signature is incompatible with our debug-signed APK. The app update API last reported app `0.11.1`, latest `0.11.0`, `appUpdate = false`.
- The active Mac LAN listener was verified on port `8766`; the Android device and Mac are on the same `192.168.1.x` network, and a TCP connection from Android to the Mac listener succeeded.

### Wi-Fi pairing status

- PhoneBox's own HTTPS Wi-Fi listener is enabled on the Mac. This is **not** Android Wireless debugging and does not require Android 11.
- The phone was still physically connected over USB at the last check. The USB-to-Wi-Fi transition has not yet been verified by unplugging the cable.
- Once USB is removed, verify that the panel changes from `Mac · USB` to Wi-Fi and remains live. If it does not, reconnect USB and use **Settings → General → Wi-Fi & Tailscale → Pair a phone over Wi-Fi** to scan the QR code.
- To use the phone with Windows, configure and pair the Windows host separately. The Mac's LAN setting and host key do not automatically configure Windows.

## Update and signing plan

- Do not point the update checker to the fork until the fork has a compatible first release. It currently has no releases.
- The Mac's local config still checks the upstream repository, but automatic installation is off. A newer official release can be reviewed and manually merged; it must not be auto-installed over the custom APK.
- When an official release contains changes we want, fetch its tag from `upstream`, merge/rebase it into this branch, preserve our custom commits, resolve and verify conflicts, then bump the custom version above that upstream release.
- A future own release should publish the agent and APK artifacts the updater expects. Before that, establish a stable Android keystore and configure the release workflow's keystore secrets. The app must keep the same signing key for in-place Android updates.
- Mac release artifacts also need the stable macOS signing certificate used by the release workflow; replacing the installed agent with a different signature can reset privacy permissions.
- Do not publish the release without explicit authorization.

## Build and verification already done

- Android `:app:assembleDebug` succeeded for `0.11.1`.
- `python3 tools/check-release.py` passed for `0.11.1`, catalog counts, and language metadata.
- A targeted .NET update-status test was run and exited successfully.
- The macOS `dotnet publish` output for `0.11.1` was created locally in `/private/tmp/phonebox-0.11.1-osx-arm64`. It emitted existing NU1900 (NuGet vulnerability feed unavailable) and CS0649 warnings. It was not installed over the signed Mac agent.
- `git diff --check` passed before the branch was pushed.
- No full project test suite or production release was run.

## Suggested next steps on Windows

1. Read this handoff and `docs/COPILOT-VSCODE.md`.
2. Check out `feat/copilot-vscode-phone-approvals` and confirm `git status` is clean.
3. Pair the Galaxy with the Windows PhoneBox agent (USB or PhoneBox's Wi-Fi QR pairing). Allow PhoneBox through Windows Firewall for the private network if prompted.
4. Verify the Android screen standby behavior and Wi-Fi fallback; the five-minute timer is in the APK, but the physical screen-off moment also depends on Android's screen timeout.
5. Continue the `scope decision` hook investigation and test which VS Code notifications are exposed by the installed Copilot version. Do not introduce a hook that takes over tool execution.
6. Before publishing any release, establish and back up a stable signing key, configure release secrets, and get explicit approval to publish.

## Prompt to continue in the next Codex chat

> Read `docs/HANDOFF-WINDOWS.md`, then continue PhoneBox development on branch `feat/copilot-vscode-phone-approvals`. Use the personal fork `fniloBlue/phonebox`; do not publish to `ersinkoc/phonebox`. Preserve the existing work. First verify the current branch, Git status, Android device connection, and whether the Wi-Fi pairing has been proven without USB. Continue with the outstanding items in this handoff. Do not create a public release without my explicit authorization.
