# Agent skills and recommended extensions

This directory contains EatMe's project skills:

- [Build](build/SKILL.md): implement a requested change in an isolated worktree.
- [Refresh docs](refresh-doc/SKILL.md): keep Markdown documentation current with code and configuration changes.
- [Conventional commits](conventional-commit/SKILL.md): draft and create commit messages in the repository's format.

## Recommended Codex extensions

These extensions are installed for your Codex environment; this repository does not install them automatically.

### Matt Pocock skills

Add the marketplace and install the plugin:

```sh
codex plugin marketplace add mattpocock/skills
codex plugin add mattpocock-skills@mattpocock
```

Then run `/setup-matt-pocock-skills` once in this repository to configure the skills for the project. The plugin updates itself when Codex starts. See the [Matt Pocock skills README](https://github.com/mattpocock/skills#readme) for details.

### Ponytail

Add the marketplace and install the plugin:

```sh
codex plugin marketplace add DietrichGebert/ponytail
codex plugin add ponytail@ponytail
```

In Codex, open `/hooks`, review and trust Ponytail's lifecycle hooks, then start a new thread (or restart the Codex app). Ponytail's hooks require Node.js to be available on the `PATH` Codex inherits. Check with `node --version`; if the hook reports `node: command not found` or exits with code 127, make Node available on that non-interactive `PATH` and restart Codex. See the [Ponytail install guide](https://github.com/DietrichGebert/ponytail/blob/main/INSTALL.md) for details.
