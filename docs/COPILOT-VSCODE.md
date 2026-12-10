# GitHub Copilot in VS Code

PhoneBox mirrors Copilot session status and can alert your paired phone when Copilot asks a question through the
`AskUserQuestion` tool. VS Code remains the only authority for tool permissions; PhoneBox does not gate tool calls.
Optional reply cards can be enabled separately, but are off by default because a finished turn does not require user
action.

## What to expect

The question alert uses a `PreToolUse` observer for `AskUserQuestion`. It starts a detached notification helper and
returns `{}` immediately: it does not send a permission decision, alter tool arguments, wait for PhoneBox, or forward
the question and choices. Answer in VS Code. VS Code's selected permission mode (for example **Allow all**) still
controls tool permissions. The Copilot `notification` hook is documented for CLI notifications, not as a VS Code
Copilot event, so it is not used here.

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
    "PreToolUse": [
      { "type": "command", "matcher": "AskUserQuestion",
        "bash": "python3 \"$HOME/.copilot/hooks/phonebox-bridge.py\" question-vscode >/dev/null 2>&1 || true",
        "powershell": "python \"$env:USERPROFILE\\.copilot\\hooks\\phonebox-bridge.py\" question-vscode *> $null; exit 0",
        "timeoutSec": 1 }
    ]
  }
}
```

The `userPromptSubmitted` hook updates status in PhoneBox. The `PreToolUse` observer only matches `AskUserQuestion`;
the bridge checks the event name and sends a generic alert without forwarding the event payload. Both shell wrappers
fall through successfully if the helper is unavailable, and the one-second timeout is fail-open. It does not decide or
approve a tool call. Prompts, conversation transcripts, question text, choices, and tool results are not sent to
PhoneBox by these hooks.

This alert works only when Copilot represents the interaction as an `AskUserQuestion` tool call. Scope-decision or
other VS Code dialogs that use a separate UI channel do not necessarily emit that event; verify the event in the
installed Copilot version before relying on it.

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
