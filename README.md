# Moderator Assistant

A lightweight client-side moderation helper for **MixerGrief**. It brings the rule index and punishment-command preparation into one convenient Minecraft screen.

<p align="center">
  <strong>Fabric · Minecraft 1.21.11 · Java 21</strong>
</p>

## Features

- Browse and search the moderation rule index.
- View full rule titles and descriptions while reviewing a case.
- Prepare punishment commands with a short, moderator-written reason.
- Choose supported punishment types and durations where the rule allows them.
- Review the command in a confirmation screen before sending it.
- Edit the local rule data in `config/moderator-assistant/rules.json`.
- Open the assistant with **Right Shift** (the key can be changed in Minecraft's Controls settings).

> **Important:** This is a helper for moderators, not an authority on current project policy. Always check the latest [official MixerGrief rules](https://f.mixergrief.net/threads/obshchiye-pravila-proyekta.2003/) and follow staff instructions. The moderator is responsible for every action and command.

## Installation

1. Install **Fabric Loader** for Minecraft **1.21.11**.
2. Make sure Java 21 is available to your Minecraft launcher.
3. Download the latest `.jar` from the repository's [Actions artifacts](../../actions) or Releases, when a release is published.
4. Put the JAR into the Minecraft `mods` folder.
5. Launch the game with the Fabric profile.

The mod is client-side; it does not need to be installed on the server.

## Usage

1. Join the server with your moderator account.
2. Press **Right Shift** to open the assistant.
3. Find the relevant rule and review its description.
4. Enter the player name, duration (if applicable), and a concise reason.
5. Check the prepared command carefully before confirming it.

The reason field is intended for a short explanation of the actual violation, not a copy of the full rule heading.

## Configuration

The rule index is stored at:

```text
.minecraft/config/moderator-assistant/rules.json
```

You can edit this file to adjust the local list. Keep a backup before making changes. The built-in index may be restored or merged when the mod starts.

## Building from source

The GitHub Actions workflow builds the mod using Java 21 and Gradle 9.2.1.

- `build-tools/project-source.zip` — original Gradle/Fabric project source.
- `build-tools/patches/RulesRepository.java` — source patch used by the build workflow.
- `.github/workflows/build.yml` — automated build and artifact upload.

To run a build, open the **Actions** tab and start **Build Moderator Assistant**, or push a commit to `main`.

## Project layout

```text
.
├── .github/
│   └── workflows/
│       └── build.yml
├── build-tools/
│   ├── patches/
│   │   └── RulesRepository.java
│   └── project-source.zip
└── README.md
```

## Disclaimer

This is an unofficial community utility and is not affiliated with or endorsed by MixerGrief. Use it only when authorized to moderate, and verify every punishment against the current rules and staff procedures.
