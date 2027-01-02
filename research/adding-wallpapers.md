# Adding New Wallpapers to FanTemp (Grok Imagine / Custom Art)

FanTemp keeps its APK small by bundling only tiny 180×320 thumbnails inside the app while downloading full-resolution 1080×1920 WebP wallpapers on demand from the public GitHub repository:

- **Wallpaper Hosting Repo**: `https://github.com/Micky9889900/fantemp-wallpapers`
- **App Catalog File**: `app/src/main/assets/wallpapers_catalog.json`
- **App Thumbnails Folder**: `app/src/main/assets/wallpapers_thumbs/`
- **Free Bundled Folder** *(optional, only if free offline)*: `app/src/main/assets/wallpapers_free/`

---

## Step-by-Step Guide to Add a New Wallpaper

### 1. Prepare the 9:16 Image (1080×1920 WebP)
Convert your Grok Imagine PNG/JPG into a crisp 1080×1920 full-res WebP and a 180×320 thumbnail WebP (using the next ID, e.g. `wp_82`):

```bash
python3 - <<'PY'
from PIL import Image
src = Image.open("my_new_grok_wallpaper.png").convert("RGB")
src.resize((1080, 1920), Image.LANCZOS).save("wp_82.webp", "WEBP", quality=88)
src.resize((180, 320), Image.LANCZOS).save("wp_82_thumb.webp", "WEBP", quality=78)
PY
```

### 2. Upload the Full-Res WebP to `fantemp-wallpapers`
Copy `wp_82.webp` into `wallpapers/wp_82.webp` in `Micky9889900/fantemp-wallpapers`, commit, and push to `main`.
Its raw URL will automatically be:
```
https://cdn.jsdelivr.net/gh/Micky9889900/fantemp-wallpapers@<commit>/wallpapers/wp_82.webp
```

### 3. Add the Thumbnail to the FanTemp App
Copy `wp_82_thumb.webp` to:
```
/workspace/fantemp/app/src/main/assets/wallpapers_thumbs/wp_82.webp
```
*(If you want it to be **free & available offline**, also copy the full-res `wp_82.webp` to `app/src/main/assets/wallpapers_free/wp_82.webp` and set `"isFree": true`.)*

### 4. Append an Entry to `wallpapers_catalog.json`
Open `/workspace/fantemp/app/src/main/assets/wallpapers_catalog.json` and add a JSON object to the array:

```json
  {
    "id": "wp_82",
    "title": "Neon Dragon Rig",
    "category": "Gaming Setups",
    "isFree": false,
    "remoteUrl": "https://cdn.jsdelivr.net/gh/Micky9889900/fantemp-wallpapers@<commit>/wallpapers/wp_82.webp"
  }
```

### 5. Supported Categories
Use any existing category (or add a new one — category chips are built dynamically from the JSON!):
- `Gaming Setups`
- `Cyberpunk City`
- `Cyber Warriors & Mechs`
- `Hacker & Matrix`
- `Synthwave`
- `Esports Neon`
- `Sci-Fi HUD`
- `Neon Supercars`
- `Robots & AI Cores`
- `Glitch Art`
- `Neon Fans`
- `Ice & Frost`
- `Circuit Maze`
- `Nebula`
- `Liquid Glass`
- `Dark AMOLED`

### 6. Rebuild & Verify
Run `./gradlew clean assembleRelease bundleRelease testDebugUnitTest` — the new wallpaper appears immediately in the gallery, Home card count updates automatically (`catalog.size`), and no copyrighted logos or brands should be included.

---

## v1.3.0 catalog notes

- The catalog now has 524 wallpapers: the 24 originals (`wp_01`–`wp_24`) plus 500 new ones named `<style>_<nn>`.
- `category` is a stable key: cyber, gaming, fan, circuit, fireice, galaxy, mecha, abstract, anime_warrior, sportscar, skull, dragon, wolf, samurai, hacker, synthwave, lava, ice, amoled, gamer_girl. Display names come from `wp_cat_<key>` strings in all 8 languages.
- `isNew: true` shows the NEW badge.
- Free rule: the first 2 entries of each category are free. Keep `isFree` in sync with that order.
- `remoteUrl` uses the jsDelivr CDN pinned to a commit of fantemp-wallpapers.
