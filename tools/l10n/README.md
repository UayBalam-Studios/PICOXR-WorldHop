# World Hop in Simplified Chinese (D59)

`build_l10n.py` exports what to translate, checks drafts and merges them; the English stays the source. Chinese
airport names are separate: `tools/build_airports.py --zh-names` (see `tools/airport_names_zh.py`).

```bash
python3 -I tools/l10n/build_l10n.py --export            # all entries; add --stale for only the stale and missing ones
python3 -I tools/l10n/build_l10n.py --check tools/input/l10n/zh-Hans/strings_1.txt
python3 -I tools/l10n/build_l10n.py --merge tools/input/l10n/zh-Hans/*.txt
python3 -I tools/l10n/build_l10n.py --self-test
```

Drafts live in the git-ignored `tools/input/l10n/zh-Hans/`. The committed Chinese is the source of truth: `--merge`
lays drafts over it, and every translation records the hash of the English it was made from, so a changed English
line fails `--self-test` and the app's tests until its Chinese is updated (`--export --stale` writes just those).

## Filling a draft

Each block is one entry. Fill the `zh:` line (`zh.other:` for a plural; Chinese has one form). Keep the `@` and `en:`
lines exactly as they are. When unsure, add a `!:` line with a short note for the reviewer; it shows first on the
review page. `\n` in a line is a line break. Run `--check` on your file until it reports no problems.

## How World Hop speaks Chinese

- **Readers:** mainland China, Simplified characters only. Friendly and short; **你**, never 您. Chupi, the
  hummingbird, is warm and a little playful, never childish.
- **Names kept:** World Hop and Chupi stay in Latin letters. Airport codes (TIJ, HND) and flight numbers stay.
- **The glossary** (`glossary.zh-Hans.tsv`) is binding; its `must` terms are checked (Save plan is always 保存计划).
- **Punctuation:** Chinese full-width marks in Chinese sentences (，。！？：；（）、“”). Lists of names use 、. The dot
  separator ` · ` stays as the English has it.
- **Spacing:** a half-width space between Han and Latin letters or digits (`Google 航班`, `3 天`, `和 Chupi 聊聊`); none
  next to full-width punctuation.
- **Numbers:** Arabic digits, every one the English has. Placeholders (`%1$s`, `%2$d`, `%%`) all stay; you may move them.
- **Place names:** the mainland's established form (Xinhua): 悉尼, 迪拜, 新西兰, 伊斯坦布尔, never Taiwan or Hong Kong
  forms (`data/mainland_names.tsv` lists the common ones, which are refused). Taiwan, Hong Kong and Macau, named as
  places, are 中国台湾, 中国香港, 中国澳门.
- **Sights and places:** the established Chinese name when there is one (Space Needle is 太空针塔). Otherwise translate
  what it is, or transliterate, and add a `!:` note. Keep a Latin name only where Chinese readers see it in Latin too
  (a brand), never a plain English word.
- **Meal picks** never name the meal: no 早餐, 午餐, 晚餐, 早饭, 午饭, 晚饭, 宵夜 or 早午餐 in a pick's title. The card says
  the meal; the title says the place or the dish (“Pastéis de Belém” is 贝伦蛋挞老店).
- **Lengths** count columns, a Han character being two: an idea's title at most 60 (about 28 characters), its note 40,
  an area 24, a place's name 32, its pitch 90, what peaks 40, a city's place line 48, a landmark's name and its fact 60.
  UI labels stay as short as the English or shorter; a button is best at 2 to 6 characters.
- **What peaks** (`peakN`) is a short noun phrase: cherry blossoms is 樱花, the northern lights 北极光.
- **Characters:** every Han character in GB2312, or in `data/rare_hans.txt` once reviewed; no kana, no full-width
  Latin letters or digits.
