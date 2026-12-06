# Third-party notices — Al-Moshaf

## Application code

Original application source is licensed under the MIT License, copyright © 2026 Abdullah Qatan. See [`LICENSE`](LICENSE). The app-code license does not replace the separate license or terms applicable to external content, fonts, or other third-party material.

## npm packages in `package-lock.json`

This inventory is generated from the committed npm lockfile and lists **96 locked packages** (development/build dependencies may not be shipped in the installed app). The corresponding SPDX license identifiers and package versions are:

### [0BSD](https://spdx.org/licenses/0BSD.html) — 1 package(s)

Permits use, copying, modification, and distribution for any purpose, with an explicit warranty disclaimer.

`tslib@2.8.1`

### [Apache-2.0](https://spdx.org/licenses/Apache-2.0.html) — 1 package(s)

Permits use, modification, and redistribution; includes a patent grant. Preserve the license and notices, mark modified files, and note that it does not grant trademark rights.

`elementtree@0.1.7`

### [BlueOak-1.0.0](https://opensource.org/license/blueoak-1-0-0) — 10 package(s)

Permissive OSI-approved license with a patent grant. Include the license text or its link. Provided without warranty or liability.

`chownr@3.0.0`, `glob@13.0.6`, `lru-cache@11.5.3`, `minimatch@10.2.6`, `minipass@7.1.3`, `package-json-from-dist@1.0.1`, `path-scurry@2.0.2`, `rimraf@6.1.3`, `tar@7.5.22`, `yallist@5.0.0`

### [ISC](https://spdx.org/licenses/ISC.html) — 12 package(s)

Permits use, copying, modification, and distribution (including commercial use) while retaining the copyright and permission notice. No warranty.

`@capacitor/synapse@1.0.4`, `@isaacs/fs-minipass@4.0.1`, `at-least-node@1.0.0`, `graceful-fs@4.2.11`, `inherits@2.0.4`, `ini@4.1.3`, `isexe@2.0.0`, `sax@1.1.4`, `semver@7.8.5`, `signal-exit@3.0.7`, `split2@4.2.0`, `which@2.0.2`

### [MIT](https://spdx.org/licenses/MIT.html) — 71 package(s)

Permissive license allowing commercial/non-commercial use, modification, redistribution, sublicensing, and sale. Include the copyright notice and license text. No warranty or liability.

`@capacitor/android@7.6.9`, `@capacitor/cli@7.6.9`, `@capacitor/core@7.6.9`, `@capacitor/filesystem@7.1.8`, `@capacitor/local-notifications@7.0.4`, `@capacitor/preferences@7.0.4`, `@ionic/cli-framework-output@2.2.8`, `@ionic/utils-array@2.1.6`, `@ionic/utils-fs@3.1.7`, `@ionic/utils-object@2.1.6`, `@ionic/utils-process@2.1.12`, `@ionic/utils-stream@3.1.7`, `@ionic/utils-subprocess@3.0.1`, `@ionic/utils-terminal@2.3.5`, `@types/fs-extra@8.1.5`, `@types/node@26.6.3`, `@types/slice-ansi@4.0.0`, `@xmldom/xmldom@0.9.12`, `ansi-regex@5.0.1`, `ansi-styles@4.3.0`, `astral-regex@2.0.0`, `balanced-match@4.0.4`, `base64-js@1.5.1`, `bplist-parser@0.3.2`, `brace-expansion@5.0.12`, `buffer-crc32@0.2.13`, `color-convert@2.0.1`, `color-name@1.1.4`, `commander@12.1.0`, `cross-spawn@7.0.6`, `debug@4.4.3`, `define-lazy-prop@2.0.0`, `emoji-regex@8.0.0`, `env-paths@2.2.1`, `fd-slicer@1.1.0`, `fs-extra@11.4.1`, `fs-extra@9.1.0`, `is-docker@2.2.1`, `is-fullwidth-code-point@3.0.0`, `is-wsl@2.2.0`, `jsonfile@6.2.1`, `kleur@3.0.3`, `kleur@4.1.5`, `minizlib@3.1.0`, `ms@2.1.3`, `native-run@2.0.3`, `open@8.4.2`, `path-key@3.1.1`, `pend@1.2.0`, `plist@3.1.1`, `prompts@2.4.2`, `readable-stream@3.6.2`, `safe-buffer@5.2.1`, `shebang-command@2.0.0`, `shebang-regex@3.0.0`, `sisteransi@1.0.5`, `slice-ansi@4.0.0`, `string-width@4.2.3`, `string_decoder@1.3.0`, `strip-ansi@6.0.1`, `through2@4.0.2`, `tree-kill@1.2.2`, `undici-types@8.9.0`, `universalify@2.0.1`, `untildify@4.0.0`, `util-deprecate@1.0.2`, `wrap-ansi@7.0.0`, `xml2js@0.6.2`, `xmlbuilder@11.0.1`, `xmlbuilder@15.1.1`, `yauzl@2.10.0`

### [Unlicense](https://spdx.org/licenses/Unlicense.html) — 1 package(s)

Dedicates work to the public domain to the extent allowed by law, with broad fallback permission where dedication is unavailable. No warranty.

`big-integer@1.6.52`

## Fonts

The interface requests Amiri, Noto Naskh Arabic, and Harmattan from Google Fonts. These font families are published under the SIL Open Font License 1.1. Font licensing is separate from the application's MIT license; see the [OFL terms](https://openfontlicense.org/).

## Android build libraries

The generated Capacitor Android project uses AndroidX and Capacitor Android libraries. AndroidX is distributed under Apache License 2.0; review notices in the exact generated dependency graph when producing a release. This generated Gradle dependency graph is not represented by the npm lockfile inventory above.

## Recitation audio

Optional recitation downloads use the AlQuran.cloud index only to discover audio URLs, then download from the Islamic Network audio CDN (`api.alquran.cloud` and `cdn.islamic.network`). The app accepts only HTTPS audio URLs from the official CDN, stores user-selected files in private app storage, and does not commit or re-host MP3 files. Recitations remain copyrighted by the reciter or other rights holder; the source terms are not a Creative Commons or public-domain grant and do not establish blanket commercial redistribution rights. The app presents the feature for personal or educational use subject to the current official terms. See [`QURAN_AUDIO.md`](QURAN_AUDIO.md) and <https://alquran.cloud/terms-and-conditions> before release.

## Quran, translation, and tafsir content

- Unified data repository: [`Abdullah-Qatan-AQ/al-moshaf-data`](https://github.com/Abdullah-Qatan-AQ/al-moshaf-data) provides Arabic Quran pages, Tafsir Center datasets, Tanzil English and Indonesian translations, and the Al-Jami Al-Wajiz commentary.
- Arabic Quran text: Tanzil Project, CC BY 3.0 with verbatim/no-change terms; preserve attribution and the source link.
- Repository-hosted Arabic and English Mukhtasar tafsir: [`tafsir/ar-mukhtasar.json`](https://github.com/Abdullah-Qatan-AQ/al-moshaf-data/blob/main/tafsir/ar-mukhtasar.json) and [`tafsir/en-mukhtasar.json`](https://github.com/Abdullah-Qatan-AQ/al-moshaf-data/blob/main/tafsir/en-mukhtasar.json), extracted from the official [`tafsircenter/tafsir-mcp-data`](https://huggingface.co/datasets/tafsircenter/tafsir-mcp-data) fields `Mukhtasarar` and `Mukhtasaren`. The source declares CC BY 4.0 and explicitly permits sharing, adaptation, and commercial use with attribution to Tafsir Center for Quranic Studies (https://tafsir.net), a license link, and a change notice.
- The application reads these datasets from the unified data repository. After the user downloads a tafsir, the app caches it in the app's private storage for offline use; no tafsir JSON is bundled in the application repository. It does not call any translation or tafsir API. The repository currently contains no Indonesian tafsir dataset.
- AlQuran.cloud is used only as an emergency fallback for Arabic Quran page text when the repository file is unavailable. Its published terms allow paid apps with respectful attribution and require faithful Uthmani text; no translation or tafsir data is requested.

The in-app **About** screen summarizes these licenses and attributions. This notice is a developer inventory, not legal advice and not a substitute for source license review or counsel.
For commercial distribution, also review [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md), [`TERMS_OF_USE.md`](TERMS_OF_USE.md), and [`COMMERCIAL_READINESS.md`](COMMERCIAL_READINESS.md). The app code license does not replace upstream attribution and source terms.

## Al-Jami Al-Wajiz

The Arabic commentary is authored by Sheikh Dr. Ayman Fath Al-Amer and sourced from [quran-tafsir-jami-wajiz](https://github.com/yamanamr/quran-tafsir-jami-wajiz). It is licensed [CC BY-ND 4.0](https://creativecommons.org/licenses/by-nd/4.0/); redistribution requires attribution, a license link, and a change notice, and may not distribute modified commentary wording. The canonical source and verbatim ayah strings are retained in the data repository; 114 delivery shards only partition records by surah. The app verifies the pinned manifest and each shard SHA-256 before parsing, strips active/unreviewed HTML and CSS, and turns only validated Quran references into in-app tafsir links. The in-app About screen links to the upstream source and license and discloses these technical display/delivery changes.
