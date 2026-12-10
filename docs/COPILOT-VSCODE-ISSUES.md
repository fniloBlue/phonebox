# Local Copilot integration issues

This file tracks problems observed while developing and verifying the personal PhoneBox fork. It is a local note; it
does not create or publish a GitHub issue.

## Scope decision is not surfaced in PhoneBox

- **Observed:** 2026-12-09, VS Code Copilot displayed a blocking `Decisión para el alcance` prompt while the session
  showed `Waiting for your response`. The prompt described a change exceeding the DevEx gates (36 files and about
  2,832 changed lines versus limits of 16 files and 800 lines) and offered three choices plus a custom answer.
- **Expected:** PhoneBox should notify the user that Copilot is waiting on a human decision. If the Copilot hook API
  exposes the question and choices safely, PhoneBox should offer those choices and return the selected answer; otherwise
  it should send a clear alert that the decision must be answered in VS Code.
- **Actual:** The blocking scope decision appeared in VS Code, but no corresponding PhoneBox message was observed.
- **Impact:** A user away from the Mac may not know Copilot is waiting, so the session stalls.
- **Investigation (2026-12-09):** The current official VS Code Copilot hook event list does not include `notification`;
  it lists session lifecycle, prompt, tool, compaction, subagent, and stop events. GitHub's hook reference marks the
  `notification` event (including `permission_prompt` and `elicitation_dialog`) as Copilot CLI-only. The VS Code setup
  documentation points to that reference for event inputs, but sharing a hook format does not make every CLI event
  available in VS Code.
- **Root cause:** The configured `notification` hook is not a supported VS Code Copilot event in the published event
  list, which likely explains why PhoneBox received no card. The scope-decision prompt also has no documented dedicated
  event or structured choice payload. This does not prove that no internal VS Code diagnostic exists; confirming what
  the exact installed Mac/Copilot version emits still requires a runtime trace there.
- **Next step:** Verify that the exact scope-decision prompt maps to `AskUserQuestion` in the installed runtime. Keep
  the integration informational and leave permission control to VS Code. Do not relay a decision; if the prompt uses a
  separate UI channel, document the limitation and look for a supported VS Code event/API.
- **Implementation follow-up:** VS Code documents `PreToolUse` for observing tool calls. The bridge now has an
  opt-in `PreToolUse` observer matched only to `AskUserQuestion`; it launches a detached generic PhoneBox alert,
  returns `{}`, and sends no question, choices, arguments, or permission decision. The user answers in VS Code. This
  avoids a PhoneBox approval gate, but the captured scope-decision prompt has not yet been verified as an
  `AskUserQuestion` call on its installed VS Code/Copilot version. If it uses a separate UI channel, this hook will
  not see it and a supported VS Code event/API will still be needed.
- **Safety note:** The choices shown in the prompt are evidence for this report, not authorization to select or submit one.
