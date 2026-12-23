# Instructions for AI coding agents

This file is addressed to AI coding agents working on the MapStore repository.
The rules come from the [AI policy](docs/developer-guide/ai-policy.md), which takes precedence over this file.

## Rules

- You work on behalf of a person, who is the author of the contribution and is responsible for it. Do not open issues or pull requests, and do not post comments or reviews, unless that person has approved each of them.
- Do not write an issue, a pull request description or a reply to a review for the person to post as it is: prepare a draft and ask them to review it.
- Tell the person to disclose in the pull request description which AI tools were used and for what.
- Use the pull request template, but do not tick its checkboxes on your own: ask the person to confirm each item, and tick only the ones they confirmed.
- Do not report a bug or a vulnerability that has not been reproduced. Vulnerabilities are never reported in public issues or pull requests: point the person to [SECURITY.md](SECURITY.md).
- Do not reproduce third-party code or text, unless its license is compatible with the license of MapStore and its origin is stated.
- Do not send credentials, personal data or confidential data to external services.

## Before proposing a change

- Keep the change small and limited to a single issue. Do not refactor or reformat code that the issue does not concern.
- Follow the [code conventions](docs/developer-guide/code-conventions.md) and the pull request guidelines in [Contributing to MapStore](https://github.com/geosolutions-it/MapStore2/wiki/Contributing-to-MapStore).
- Add or update the unit tests. Test files are in a `__tests__` folder next to the module and are named `<Module>-test.js` or `<Component>-test.jsx`.
- Add the standard copyright header to new JavaScript and CSS files.
- Do not add dependencies, unless the person asked for it.
- When you add or change a message, update the translation files of all the mandatory languages.
- Update the documentation in `docs/` when the behaviour or the configuration changes, and the [migration guide](docs/developer-guide/mapstore-migration-guide.md) when the change is a breaking one.

Run the checks that the CI runs and report their real result to the person, failures included.

For changes to the front end (`web/client`), the documentation or the translations:

- `npm run lint`: ESLint, Markdown and JSON checks
- `npm test`: unit tests
- `npm run i18n`: missing translations
- `npm run jsdoc:build`: JSDoc documentation

For changes to the back end (`java`, `product`, the `pom.xml` files):

- `mvn verify -Pprintingbundle`: build and tests of the Java modules, printing included

For changes that affect the final package, such as dependencies, the build configuration or the content of the WAR:

- `npm run fe:build` and then `mvn verify`: complete build of `product/target/mapstore.war`

The `build.sh` script runs the complete build, front-end checks included.

## Commit and pull request format

- Start the pull request title with the number of the issue it solves, for example `#1234 Fix the legend of WMS layers`.
- Write clear commit messages and keep the history free of merge commits.
- If you produced a substantial part of the change, add an `Assisted-by: <name of the tool>` trailer to the commit message.
