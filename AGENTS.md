# Documentation Guidelines

Rules for adding KDoc and explanatory comments to Kotlin code in this project.
Goal: make code easy to understand later, for the author or anyone new to it.

## Scope

- Apply only to code I point you at (file, package, or selection).
- Comments and KDoc only. Do not change logic, names, formatting, or imports.

## KDoc

- Document every public and internal class, function, and property that lacks KDoc. Skip trivial private members.
- Start with a one-sentence summary of what the declaration does.
- Add detail only when behavior isn't obvious: defaults, resolution order, edge cases, side effects.
- Use `@param`, `@return`, and `@throws` only when they add information beyond the name and type.
- Link related declarations with `[brackets]`.

### Composables

- Document which `CompositionLocal`s are read.
- Describe how the `modifier` is applied.
- Describe accessibility behavior, such as semantics and content descriptions.

## Inline comments

- Group related lines into logical sections, with one short comment above each.
- Explain **why**, not **what**. Cover non-obvious choices:
    - parameter shadowing
    - `remember` keys
    - modifier ordering
    - performance tradeoffs
    - workarounds
- Don't comment self-explanatory lines or restate the code.
- Keep each comment to one or two lines.

## Style

- Match the existing code style and the tone of existing KDoc.
- Prefer fewer, more useful comments over many shallow ones.

## Project glossary

<!-- Add custom terms so the agent explains them correctly. Examples: -->
- `Slot`: base layout node used by components.
- `StyleResolver`: supplies theme-driven styling such as content color.

## Issues found

Do not fix bugs, unreachable code, or naming problems. List them in a short
**Notes** section at the end of your reply.

## Output

When finished, summarize which files were documented and list any notes.