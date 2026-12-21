# 🔭 X-Ray Spyglass

A lightweight Minecraft Fabric mod that empowers the **Spyglass** with **X-Ray vision** and **Full Brightness (Night Vision)** exclusively when scoped in.

---

## ✨ Features

- **🎯 Scope-Activated Only**: X-Ray and Fullbright activate dynamically **only while holding the Spyglass**. Release right-click, and everything instantly reverts to normal.
- **🧱 Classic Real-Block X-Ray**: Makes stone, deepslate, dirt, and underground terrain completely transparent, revealing the **ACTUAL 3D ORE BLOCKS** with their original vanilla textures (Diamond Ore, Deepslate Diamond, Ancient Debris, Gold, Iron, Redstone, Lapis, Coal, Chests, Spawners, and Lava)!
- **🔍 No Zoom Mode (Normal FOV)**: Disables telescope zoom when looking through the spyglass so your field of view stays wide and comfortable.
- **💡 Instant Full Brightness**: Eliminates darkness, shadows, and fog while scoped, illuminating all exposed ores across underground caves.
- **📐 Optional Wireframe & Ore Tags**: Optional 3D bounding box outlines and floating text labels over ores (can be toggled ON or OFF in Mod Menu).
- **👾 Entity ESP Through Walls**: Monsters, animals, and other players illuminate with a bright outline through solid stone while scoped.
- **👁️ Clear Panoramic Scope**: Option to remove the obstructive black spyglass vignette border for an unobstructed wide-screen view.
- **🖥️ In-Game Configuration**: Full GUI available via Mod Menu.

---

## ⚙️ Configuration

Configuration is automatically saved in `.minecraft/config/xray_spyglass.json`:

```json
{
  "enabled": true,
  "classicXRay": true,
  "fullbright": true,
  "xrayOres": true,
  "noZoom": true,
  "wireframe": false,
  "showRealOreLabel": false,
  "scanRadius": -1,
  "glowEntities": true,
  "clearSpyglassOverlay": true,
  "showChests": true,
  "showSpawners": true
}
```

---

## 📥 Installation

1. Install **[Fabric Loader](https://fabricmc.net/)** and **[Fabric API](https://modrinth.com/mod/fabric-api)** for Minecraft 26.4.
2. Place `xray_spyglass-26.4.jar` into your `.minecraft/mods` directory.
3. *(Optional)* Install **[Mod Menu](https://modrinth.com/mod/modmenu)** for GUI configuration.
4. Launch the game, craft a Spyglass, and right-click to inspect the underground!

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
