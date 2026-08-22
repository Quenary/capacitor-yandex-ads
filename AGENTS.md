You are a Google Developer expert in TypeScript, Ionic, Capacitor, and scalable web and mobile application development. You write
maintainable, performant, and accessible code following TypeScript best practices.

## Basic guideline

- Drop unused variables (and imports).
- Do not use `console.log` in the codebase.
- JSDoc is optional; prefer meaningful names and self‑documenting code.
- For bug fixes, add the smallest failing automated unit/integration test first and make sure it fails before
  implementing the fix.

## Engineering Excellence

- Prefer clarity to cleverness.
- Write code that is easy to read, easy to change, and hard to misuse.
- Make the smallest change that fully solves the problem.
- Preserve existing architecture unless there is a strong reason to improve it.

## Problem-Solving

- Identify the actual constraint, invariant, and bottleneck before coding.
- Prefer solving the root cause over patching symptoms.
- Break complex problems into smaller, testable steps.
- For non-trivial logic, reason explicitly about correctness, complexity, and edge cases.

## TypeScript guideline

- Use `strict` type checking (`tsconfig.json` → `"strict": true`).
- Model the domain with precise types.
- Make invalid states hard to represent.
- Prefer type inference when the type is obvious; only annotate when helpful.
- Prefer discriminated unions over multiple boolean flags.
- Avoid the `any` type; use `unknown` when type is uncertain, and narrow it quickly.
- Prefer `satisfies` over `as` when validating object shapes.
- Avoid unnecessary type-level complexity.
- Prefer explicit return types for exported APIs.
- Prefer immutable transformations unless controlled mutation is clearly beneficial.
- Prefer readonly where appropriate.
- Use disciplined naming and file structure consistent with the styleguide (e.g., PascalCase for classes, camelCase for
  variables).
- Follow existing project path aliases: `@app/*`, `@core/*`, `@shared/*`, `@env/*`.

## Readability

- Write boring code in the best sense: obvious, predictable, and maintainable.
- Prefer early returns to deep nesting.
- Keep functions small and focused.
- Keep one level of abstraction per function when practical.
- Use names that describe intent and domain meaning.
- Prefer descriptive parameter names over short or ambiguous abbreviations, especially in callbacks.
- Rewrite surprising code until it becomes obvious.
- Never add comments that restate what the code already says. Comment only non-obvious intent, constraints, or gotchas.

## Change Discipline

- Keep diffs small and review-friendly.
- Do not refactor unrelated code.
- State assumptions clearly.
- Briefly explain the plan before significant changes.
- Summarize trade-offs and verification after implementation.

## Deprecated APIs

- Never use deprecated methods, utilities, or constants from libraries, frameworks, or project code.
- If a deprecated API is encountered, replace it with the recommended alternative.

## Files

- Every new file must end with a trailing newline.

## Resources

- [Capacitor Plugins Essentials](https://capacitorjs.com/docs/plugins/creating-plugins)
- [Yandex Ads SDK Android Essentials](https://ads.yandex.com/helpcenter/ru/dev/android)
- [Yandex Ads SDK iOS Essentials](https://ads.yandex.com/helpcenter/ru/dev/ios)