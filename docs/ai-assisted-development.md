# AI-assisted development at Liffey Labs

We use AI coding assistants (GitHub Copilot, Claude Code, OpenAI Codex) to go faster. **You** stay responsible for every line you merge.

## Rules
1. **Never paste secrets, keys, passwords, customer data or patient data** into an AI tool. Use made-up examples.
2. **Give it the rules.** A good prompt has: the goal, the exact rules, the edge cases, the types to use (e.g. `BigDecimal` for money), and what must not happen.
3. **Read every line.** Check it against the ticket, not against how confident it sounds. Watch for: wrong edge cases, `double` for money, missing input checks, made-up methods or libraries, personal data in logs, weak tests.
4. **Tests first or tests after, but real tests.** Exact values and boundaries. `assertNotNull` alone is not a test.
5. **Check new dependencies** exist, are maintained and have a licence we allow.
6. **Say it in the PR:** "AI-assisted: yes, reviewed by me", plus what you checked.
7. Reviewers review AI-assisted code exactly like any other code.

## Free tools you can practise with (own laptop only)
- **GitHub Copilot Free** in VS Code / Codespaces (monthly limits, no card).
- **Claude** (claude.ai) or **ChatGPT** on their free plans.
- Do not install or sign in to AI tools on shared or work computers unless your employer allows it.

## Good prompt example
> Write a Java 21 method `Invoice monthlyInvoice(int smsSent, String plan)`. Plans: STARTER (100 free, then €0.08), PRO (1000 free, then €0.06); plan names case-insensitive. Throw IllegalArgumentException for unknown/null plan or negative count. VAT 23% on net, BigDecimal, scale 2, RoundingMode.HALF_UP; never double. Do not log personal data. Also write JUnit 5 + AssertJ tests for 0, 100, 101, 1000, 1001, 1250, "pro", "GOLD", -1 and null.
