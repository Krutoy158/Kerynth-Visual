# Flatpak packaging status

A Flatpak manifest is intentionally not included yet. The repository does not currently contain a runnable Minecraft integration, application entry point, or desktop UI. Publishing a manifest now would create an installable package that cannot provide the advertised client.

When the first in-game vertical slice exists, the Flatpak work should:

- Build the native core from the tagged source revision.
- Use a documented runtime and supported architecture list.
- Keep game data in the user's application data directory.
- Avoid network access except for explicitly required, user-triggered game/runtime downloads.
- Keep Minecraft assets and libraries sourced from their legitimate distribution endpoints.
- Include desktop metadata and an actual launcher entry point.

Flatpak is a Linux distribution format; it does not replace native packaging for Windows, macOS, or BSD.
