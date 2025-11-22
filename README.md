# Stack to Nearby Chests

A Minecraft Forge mod for version 1.12.2 that allows players to quickly stack items from their inventory into nearby chests and containers with a simple keybind.

## Features

- **Quick Stacking**: Press a keybind (default: `;`) to automatically stack items from your inventory into nearby containers
- **Smart Detection**: Finds all containers within 8 blocks of the player
- **Safe Stacking**: Only stacks items that already exist in the target containers, preventing accidental item placement
- **Hotbar Protection**: Automatically skips your hotbar (slots 1-9), only stacking from your main inventory
- **Visual Feedback**: Highlights affected containers and displays detailed feedback about what was stacked
- **Multi-Container Support**: Works with chests, trapped chests, double chests, hoppers, dispensers, and modded containers that implement IInventory
- **Efficient Sorting**: Optimizes stacking by merging with existing partial stacks first

## Installation

1. Download and install [Minecraft Forge 1.12.2](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.12.2.html) (version 14.23.5.2860 or compatible)
2. Download the latest release of Stack to Nearby Chests
3. Place the `.jar` file in your Minecraft `mods` folder
4. Launch Minecraft with the Forge profile

## Usage

1. Stand near your storage chests (within 8 blocks)
2. Make sure the chests already contain at least one of the items you want to stack
3. Press the stack key (default: `;`)
4. The mod will automatically transfer matching items from your inventory to nearby chests
5. Affected chests will be highlighted, and you'll receive a message showing what was stacked

### Keybinding

The default keybind is the semicolon key (`;`). You can change this in:
- **Minecraft Controls Menu** → **Inventory** → **Stack to Nearby Chests**

## Building from Source

### Prerequisites

- JDK 8
- Git (optional)

### Build Steps

1. Clone or download this repository
2. Open a terminal in the project directory
3. Run the setup command:
   ```bash
   # Windows
   gradlew setupDecompWorkspace

   # Linux/Mac
   ./gradlew setupDecompWorkspace
   ```

4. Build the mod:
   ```bash
   # Windows
   gradlew build

   # Linux/Mac
   ./gradlew build
   ```

5. The compiled `.jar` file will be in `build/libs/`

### Development Environment

**For IntelliJ IDEA:**
```bash
gradlew genIntellijRuns
```
Then import the project in IntelliJ IDEA

**For Eclipse:**
```bash
gradlew genEclipseRuns
gradlew eclipse
```
Then import the project in Eclipse

## Technical Details

- **Mod ID**: `stacktochests`
- **Version**: 1.12.2
- **Forge Version**: 14.23.5.2860
- **Search Radius**: 8 blocks
- **Supported Containers**: Any tile entity implementing `IInventory`

## How It Works

1. When the keybind is pressed, a network packet is sent to the server
2. The server searches for all containers within 8 blocks of the player
3. For each item in the player's main inventory (excluding hotbar):
   - Checks if any nearby container already contains that item type
   - Attempts to merge with existing stacks in those containers
   - If space remains, places items in empty slots
4. Visual highlights are sent back to the client for affected containers
5. Feedback message displays total items stacked and breakdown by item type

## License

This project is licensed under the terms included in the repository. See LICENSE.txt for Minecraft Forge licensing information.

## Contributing

Contributions are welcome! Please feel free to submit issues or pull requests.

## Acknowledgments

- Built with [Minecraft Forge](https://github.com/MinecraftForge/MinecraftForge)
- Compatible with Minecraft 1.12.2
