# GitHub Copilot in VS Code

PhoneBox can show Copilot session status and ask your paired phone to approve or deny a tool call in VS Code. It uses
VS Code's Copilot `preToolUse` command hook and the existing PhoneBox approval cards. The feature is opt-in through
**Settings → AI coding agent permission prompts → Ask on the phone**.

## What to expect

`preToolUse` runs before every tool call that matches the configured matcher. VS Code does not provide a hook that
fires only when its own permission dialog would otherwise appear. When phone approval is enabled and the phone is
connected, each matching call waits for one Allow or Deny decision on the phone. Choose a narrow matcher if you do not
want every tool call to wait. A phone approval applies to that call only.

If PhoneBox is disabled, unavailable, or has no connected phone, the hook returns an empty object and VS Code continues
with its ordinary permission flow. If a request was delivered to the phone and no decision arrives before its timeout,
that tool call is denied. The hook never turns an unanswered request into an approval.

## Install the bridge

Copy `docs/copilot-cli-bridge.py` from this checkout to a stable local path. Python 3.8 or later is required. For
example, on macOS or Linux:

```sh
mkdir -p ~/.copilot/hooks
cp docs/copilot-cli-bridge.py ~/.copilot/hooks/phonebox-bridge.py
chmod 700 ~/.copilot/hooks/phonebox-bridge.py
```

Create or edit `~/.copilot/hooks/phonebox.json` and merge in the hooks below. Keep other hook entries already in the
file. Replace the script path if you copied it somewhere else.

```json
{
  "version": 1,
  "hooks": {
    "userPromptSubmitted": [
      { "type": "command", "bash": "python3 ~/.copilot/hooks/phonebox-bridge.py working", "timeoutSec": 5 }
    ],
    "agentStop": [
      { "type": "command", "bash": "python3 ~/.copilot/hooks/phonebox-bridge.py finished --notify", "timeoutSec": 5 }
    ],
    "notification": [
      { "type": "command", "matcher": "permission_prompt|elicitation_dialog",
        "bash": "python3 ~/.copilot/hooks/phonebox-bridge.py attention --notify", "timeoutSec": 5 }
    ],
    "preToolUse": [
      { "type": "command", "matcher": "Bash|PowerShell|Edit|Create|Read",
        "bash": "python3 ~/.copilot/hooks/phonebox-bridge.py approve-vscode", "timeoutSec": 135 }
    ]
  }
}
```

The first three hooks send only a status value to PhoneBox: Working, Turn finished, or Needs attention. The `preToolUse`
hook sends a redacted tool name, selected arguments, working directory, and session ID so the phone can show the request.
Prompts, conversation transcripts, environment variables, and tool results are not sent. Secret-looking argument names
and common credential patterns are redacted. Review tool arguments before enabling remote approval for a matcher.

To disable only phone approval, remove the `preToolUse` entry or turn off **Ask on the phone** in PhoneBox settings.
To remove all status reporting too, remove the other entries. Restart the VS Code Copilot session after changing hooks.

On Windows, use the `powershell` command field instead of `bash`, for example:

```json
{ "type": "command", "matcher": "Bash|PowerShell|Edit|Create|Read",
  "powershell": "python $HOME/.copilot/hooks/phonebox-bridge.py approve-vscode", "timeoutSec": 135 }
```

For a host running PhoneBox, the bridge uses `http://127.0.0.1:8765`. A second computer can use the PhoneBox HTTPS
webhook endpoint and its certificate pin and webhook key; see [Copilot CLI setup](COPILOT-CLI.md#3-connect-it-to-phonebox)
for the network setup. Keep the webhook key in the environment or a private config file, never in hook JSON committed
to a repository.

## Show GitHub Copilot quota

PhoneBox can display Copilot quota data from [CodexBar](https://github.com/steipete/CodexBar), if CodexBar is installed
and its Copilot provider is signed in on the same host as the PhoneBox agent. In PhoneBox settings, enable **GitHub
Copilot** under **AI quotas & CodexBar → Tracked AI services**, then add Copilot to a Clock, AI quotas, CodexBar or
Quota ring widget. The provider is off by default. CodexBar's Copilot sign-in and data availability depend on its own
current support and the GitHub account; PhoneBox does not ask GitHub for credentials.
