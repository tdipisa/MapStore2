# AI policy

Contributors may use AI tools (code assistants, chat models, coding agents) when working on MapStore.
This policy sets the conditions, so that code quality, security and the time of the people who review contributions are protected.

## Summary

- You are the author of what you submit, and you answer for it, whatever tool produced it.
- Submit only what you understand, have verified and could maintain.
- Say in the pull request which AI tools you used and for what.
- A person approves every action in the project spaces. Autonomous agents are not allowed.
- Review any AI-generated text before posting it, and keep issues, pull request descriptions and messages short.

## Scope

This policy applies to every contribution to the [MapStore repository](https://github.com/geosolutions-it/MapStore2) and to its back-end components, [GeoStore](https://github.com/geosolutions-it/geostore) and [http-proxy](https://github.com/geosolutions-it/http-proxy): code, tests, documentation, translations, issues, pull requests, reviews, MapStore Improvement Proposals (MIP), security reports and messages on the project mailing lists.

It applies to everyone in the same way: maintainers, GeoSolutions staff and external contributors.

It covers the use of AI tools to produce contributions. AI-based functionality inside MapStore itself is out of scope: the product has none at the moment.

## Code and documentation contributions

Every contribution must meet the following requirements, regardless of how it was produced.

- **Responsibility**: the person who submits a contribution is its author and is responsible for all of it: correctness, design, licensing and fitness for the project.
- **Understanding**: you must understand every part of what you submit, and be able to explain it and answer review questions yourself. Do not submit what you cannot explain, and do not answer a review by pasting the output of an AI tool without checking it first.
- **Correctness**: AI tools make mistakes, and finding them is your job. Before asking for a review, run the change and check it against the [code conventions](code-conventions.md#code-conventions) and the pull request guidelines in [Contributing to MapStore](https://github.com/geosolutions-it/MapStore2/wiki/Contributing-to-MapStore). Read generated tests critically: a test that only repeats the implementation proves nothing.
- **Feasibility**: a contribution should not go beyond what you could have produced yourself with reasonable research and help from other people. AI tools speed up the work; they do not replace knowledge of MapStore.
- **Maintainability**: you and the other contributors must be able to maintain the contribution over time. Remove what AI tools tend to add without need: unused abstractions, redundant comments, defensive code for cases that cannot happen, new dependencies.

Keep pull requests small and focused on a single issue. Reviewing takes more time than generating, and a contribution must be worth more to the project than the time needed to review it.

## Disclosure

If AI tools produced a substantial part of a contribution, say so in the pull request description: which tool, and for what (for example "tests drafted with tool X, then reviewed and completed by hand"). Tick the related checkbox in the pull request template.

You may also record it in the commit message with a trailer:

```text
Assisted-by: <name of the tool>
```

Disclosure helps reviewers decide where to look more carefully. It does not lower the requirements above and does not count against a contribution. Minor help, such as code completion, spell checking or translation of your own text, does not need to be disclosed.

## Agents and automation

- A person must review and approve everything an AI tool submits to the project spaces on their behalf: pull requests, commits, issues, comments and reviews.
- Agents that open issues or pull requests, or post comments or reviews, without a person approving each of them are not allowed. The only exception is for bots approved by the maintainers, such as Dependabot and the backport workflow.
- A pull request prepared with a coding agent must have a named person who started the task, reviewed the result and follows the review. That person is the author for the purposes of this policy.
- AI tools can help you review a pull request, but the review you post must be your own. Only people approve and merge pull requests.
- Bots and automation accounts acting on the repository must be approved by the maintainers.

The rules that concern coding agents are repeated in the [AGENTS.md](https://github.com/geosolutions-it/MapStore2/blob/master/AGENTS.md) file in the root of the repository, which most of these tools read before working on the code.

## Copyright and licensing

MapStore is released under the Simplified BSD License and contributors sign a [Contributor License Agreement](https://github.com/geosolutions-it/MapStore2/wiki/Contributing-to-MapStore#contributor-license-agreement). Using an AI tool does not change what you declare with it.

- Make sure you have the right to contribute what you submit under the project license. This includes checking that the terms of the tool you use do not restrict the use of its output.
- Do not submit output that reproduces third-party code or text, unless its license is compatible with the MapStore license and its origin is stated.
- Do not give AI tools material you are not allowed to share: credentials, personal data, confidential data of customers or private security reports. The only exception is for maintainers, who may analyse private security reports with AI tools approved for vulnerability handling.

## Translations

AI tools may be used to translate the messages in the translation files and the documentation. Say so in the pull request, so that native speakers know that a check is needed, and verify that placeholders and formatting are the same as in the original message.

## Issues, pull requests and discussions

Issues, pull request descriptions, review comments, MIPs and mailing list messages are written by people for people.

- Write them yourself. Text entirely generated by an AI tool is not accepted, unless you have properly reviewed it. Help with translation, grammar and spelling is fine.
- If you include the output of an AI tool, for example an analysis of a stack trace, mark it clearly and keep it separate from your own text. You are responsible for its accuracy.
- Be brief and state the point in the first sentence. Long, heavily formatted messages take the time of every reader and are likely to be ignored.
- In an issue describe what you observed: expected and actual behaviour, steps to reproduce, MapStore version and browser. Do not report a problem that you have not reproduced yourself.

## Security reports

Security reports follow the [security policy](https://github.com/geosolutions-it/MapStore2/blob/master/SECURITY.md).

- AI tools may help to find and describe a vulnerability, but you must verify that it is real and reproducible before reporting it.
- A report must include a working reproduction against a supported version of MapStore. A plausible description is not enough.
- If the reproduction is missing or incomplete, maintainers ask for it. Reports that turn out to be invented, or that still cannot be verified after that, are closed without further analysis.

## Violations

When a contribution does not appear to follow this policy, maintainers may:

- ask the author to explain why it is worth reviewing and to fix it;
- close the pull request or the issue, if the author does not do so;
- in case of repeated violations, ask the Project Steering Committee to restrict the participation of the person or the account.

Maintainers judge the contribution, not the tool: a pull request is not rejected only because AI tools were used, and it is not accepted only because their use was disclosed.

## Changes to this policy

This policy is approved by the [MapStore Project Steering Committee](https://github.com/geosolutions-it/MapStore2/wiki/Project-Steering-Committee). AI tools and the way projects deal with them change quickly, so it is expected to be revised; changes to the rules require the approval of the PSC.
