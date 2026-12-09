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
- **Root cause:** Not yet confirmed. The current PhoneBox hook configuration listens for permission and elicitation
  notifications; verify whether this VS Code scope decision emits a supported hook event or uses a separate interaction
  channel before choosing an implementation.
- **Safety note:** The choices shown in the prompt are evidence for this report, not authorization to select or submit one.
