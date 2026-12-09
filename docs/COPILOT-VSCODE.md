# GitHub Copilot in VS Code

PhoneBox mirrors Copilot session status and alerts your paired phone for configured permission or elicitation events.
VS Code remains the only authority for tool permissions; PhoneBox does not gate tool calls. Optional reply cards can be
enabled separately, but are off by default because a finished turn does not require user action.

## What to expect

The user-scoped hook configuration below does not include `preToolUse`, so it cannot pause or approve commands, edits, or
other tools. VS Code's selected permission mode (for example **Allow all**) controls those actions. The `notification`
hook asks PhoneBox to alert on VS Code `permission_prompt` and `elicitation_dialog` events. Whether every kind of
interactive question, including scope decisions, emits one of these events still needs verification.

If PhoneBox is unavailable or the phone is disconnected, VS Code still controls and continues its normal permission
flow. PhoneBox notifications do not change the tool decision.

## Install the bridge

Copy `docs/copilot-cli-bridge.py` from this checkout to a stable local path. Python 3.8 or later is required. For
example, on macOS or Linux:

```sh
mkdir -p ~/.copilot/hooks
cp docs/copilot-cli-bridge.py ~/.copilot/hooks/phonebox-bridge.py
chmod 700 ~/.copilot/hooks/phonebox-bridge.py
```

Create `~/.copilot/hooks/phonebox.json` with the hooks below. Hook files in this directory are discovered by the Copilot
harness. Keep any existing hooks in other files; applicable hooks are combined. Replace the script path if needed.

```json
{
  "version": 1,
  "hooks": {
    "userPromptSubmitted": [
      { "type": "command", "command": "python3 ~/.copilot/hooks/phonebox-bridge.py working-vscode", "timeoutSec": 5 }
    ],
    "notification": [
      { "type": "command", "matcher": "permission_prompt|elicitation_dialog",
        "command": "python3 ~/.copilot/hooks/phonebox-bridge.py attention-vscode --notify", "timeoutSec": 5 }
    ]
  }
}
```

The `userPromptSubmitted` hook updates status in PhoneBox. The `notification` hook alerts only on the configured
permission/elicitation events; it does not decide or approve a tool call. Prompts, conversation transcripts, and tool
results are not sent to PhoneBox by these hooks.

### Optional phone replies

To show a card after every completed Copilot turn and send a typed answer as the next instruction, add this hook and
turn on **Reply from the phone when VS Code Copilot finishes a turn** in PhoneBox settings:

```json
"agentStop": [
  { "type": "command", "command": "python3 ~/.copilot/hooks/phonebox-bridge.py reply-vscode", "timeoutSec": 3605 }
]
```

This card is optional and does not gate tool execution. To remove status reporting or attention alerts, remove their
respective entries. Restart the VS Code Copilot session after changing hooks.

The bridge ignores `agentStop` payloads that identify a subagent, so an agent-scoped stop hook does not create a
PhoneBox finished/reply card for every worker. The top-level turn can still create the optional reply card when enabled.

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
