# SubScan – Development Log

Notes on what was done, what was found and what was decided, sprint by sprint.
Used as a record for the final report. Newest entries go at the bottom of each sprint.

---

## Decisions

| Date | Decision | Reason |
| --- | --- | --- |
| Oct 2026 | Build one focused part of a subscription tracker: the detection engine | Supervisor advice: a full app already exists, so do one part well and measure it |
| Oct 2026 | AIB and Bank of Ireland first, Revolut and PTSB later | Biggest Irish banks, both offer CSV exports |
| Nov 2026 | Java 21 + Spring Boot with JDBC (JdbcTemplate, hand-written SQL) instead of Python/FastAPI | Matches the course, and gives control over the SQL |
| Nov 2026 | Supabase (PostgreSQL + Auth) and Render for hosting, not Azure | Free tiers, Supabase free database doesn't expire like Render's |
| Nov 2026 | Supabase Data API turned off | The Java backend connects to the database directly, the app never talks to the database itself |
| Nov 2026 | Use the Session pooler connection | The direct connection is IPv6 only and doesn't work on most home networks |
| Nov 2026 | CSV only, PDF statements are a "Won't have" for now | PDFs have no clear columns, wrapped lines and missing dates on many rows |
| Nov 2026 | Tests run on GitHub Actions for every pull request into main | Each story is built on its own branch and merged through a PR |
| Nov 2026 | Fuzzy matching moved out of #7 into its own story for Sprint 3 | Rules were enough for the Sprint 1 proof of concept |
| Dec 2026 | Keep the naive engine strict, don't widen its rules to catch more | It's the baseline the enhanced engine is compared against |

---

## Sprint 1 (16 Nov – 29 Nov 2026)

**Goal:** read AIB and BOI statements, detect the bank, clean merchant names, go / no-go check.

### Done

- #18 Spring Boot project, Supabase connection (`/api/health/db` returns 8 tables), GitHub Actions CI
- #2 AIB CSV parser
- #4 BOI CSV parser
- #6 Bank detection from the header row (`BankDetector`)
- #7 Merchant name cleaning (`MerchantCleaner`)

### Bank file formats

**AIB** (Internet Banking → Historical Transactions → Export)

```
Posted Account, Posted Transactions Date, Description, Debit Amount, Credit Amount,Balance,Transaction Type
```

- Dates are DD/MM/YYYY
- Separate Debit and Credit columns
- Spaces after some commas in the header
- Reference lines (`IE26xxxx…`, `TxnDate: 08Nov2026`) come through as their own rows with an amount of 0, these get skipped
- Newest transactions first, ends with a blank line
- Only goes back about 2 years
- The phone app only gives PDF statements, the CSV has to come from Internet Banking on a computer

**Bank of Ireland** (365 Online → account → Export your transaction history)

```
Date,Details,Debit,Credit,Balance
```

- Dates are DD/MM/YYYY
- Separate Debit and Credit columns
- Details are always padded to 20 characters with spaces, so names get cut off (e.g. `CIRCLE K M6`)
- Balance is only on the last row of each day
- Ends with a line that is just `,`
- Oldest transactions first
- **Only exports 256 lines at a time**, so a long history needs several exports

### Merchant name patterns

| Pattern | Bank | Meaning | Example |
| --- | --- | --- | --- |
| `POSC` + date | BOI | Contactless card payment | `POSC27NOV EVER DISH` |
| `POS` + date | BOI | Card payment (often online) | `POS22APR Spotify P41B` |
| `VDP-` | AIB | Visa debit, online | `VDP-SNAPFITNES* SN` |
| `VDC-` | AIB | Visa debit, in a shop | `VDC-TESCO STORE 35` |
| `D/D ` | AIB | Direct debit | `D/D SPECSAVERS` |
| `**1234` | both | Part of a card number | `VDP-Revolut**5376*` |
| `SUMUP *`, `PAYPAL *`, `SQ *` | both | Payment company, the real shop is after the `*` | `SUMUP  *WOL` |

- Spotify's reference changes every month (`P41B`, `P42B`, `P43C`…), handled with a known merchant list
- SumUp/Square are card readers used by small businesses, so "SumUp" on its own is not a merchant

### Go / no-go check

Rule: if the cleaned names find under 70% of known subscriptions, cut scope to one bank and talk to supervisor.

| Statement | Known subscriptions | Found as one merchant, 3+ payments | Result |
| --- | --- | --- | --- |
| Own BOI (Nov 2025 – Sep 2026) | 3 (Spotify, Microsoft, Zenimax) | 3 → 100% | GO |
| Volunteer AIB (Aug – Nov 2026) | 2 (Snap Fitness, Specsavers) | 2 → 100% | GO |

- VESTA \*EIR only had 2 payments in the BOI file, so it wasn't counted
- Lots of regular shops also came up 3+ times (Tesco, Cool Mix, Revolut top-ups), these need the timing and amount rules in Sprint 2

### Interesting cases to remember

- **Barber (SUMUP \*WOL):** always €20 but on irregular dates (gaps of 56, 37, 44 days). Same amount, not a subscription
- **Revolut top-ups:** paid very often but random amounts and dates
- **ACCOUNT FEE + FEES REFUNDED (AIB):** €6 charged and refunded every month, looks like a subscription but isn't
- **Specsavers (AIB):** went from €20.50 to €26, a real price increase example
- **Microsoft (BOI):** €11.99 then €12.99 with a slightly different name (`Microsoft*PC` → `Microsoft*St`)
- **CIRCLE K M6 / CIRCLE K TU** and **SUMUP \*WOL / SumUp \*Wol:** same place split in two, needs fuzzy matching

---

## Sprint 2 (30 Nov – 13 Dec 2026)

**Goal:** naive detection engine (#8) and synthetic test statements (#17).

### Naive detection engine (#8)

Rules:

- Only money going out
- Group by cleaned merchant name
- At least 2 payments
- Every gap fits one cycle: weekly 6–8 days, monthly 28–31, quarterly 88–93, yearly 360–370
- Each payment within 10% of the one before
- Confidence = payments / 6, capped at 1.0

### Naive engine on own BOI statement (Nov 2025 – Sep 2026)

| Subscription | Found? | Why |
| --- | --- | --- |
| Zenimax €12.99 | Yes (4 payments) | Gaps 31, 29, 30 days |
| VESTA \*EIR €20 | Yes (2 payments) | Gap 28 days |
| Spotify €6.99 | **No** | One gap was 32 days (23 Apr → 25 May) |
| Microsoft €11.99 → €12.99 | **No** | Irregular gaps, two charges on one day, price change |

- False positives: 0
- Precision: 2/2 = 100%
- Recall: 2/4 = 50%

**Why Spotify was missed:** the CSV date is when the bank *posted* the payment, not when it was charged. Spotify always charges on the 22nd (`POS22APR`, `POS22MAY`) but BOI sometimes posts it a few days later.

**Ideas for the enhanced engine:**

- Wider or smarter date windows, or allow one gap that's a bit off
- Use the real date from inside the description (`POS22MAY` → 22 May) instead of the posting date
- Handle price changes (Microsoft, Specsavers)
- Fuzzy matching on names

### Synthetic statements and first evaluation (#17)

The generator makes a fake statement with an answer key:
- 3 subscriptions: Spotify (22nd), Netflix (3rd), GYM PLUS (1st)
- about 10 random shop payments a month (noise)
- a barber at €20 every 35–59 days (not a subscription)
- 0–3 day posting delays on subscriptions, like real banks
- fixed random seed (42) so results are the same every run

Naive engine on 12 months of synthetic data:

| Data | Precision | Recall | F1 |
| --- | --- | --- | --- |
| Perfect dates | 1.0 | 1.0 | 1.0 |
| 0–3 day posting delays | 0.0 | 0.0 | 0.0 |

The naive rule needs every gap to be 28–31 days, so one late payment over 12 months
rejects the whole subscription. No false positives in either run (shops and barber ignored).
This is the main reason for the enhanced engine.

---

## Sprint 3 (14 – 27 Dec 2026)

**Goal:** start the enhanced engine (handle posting delays) and fuzzy matching (#22).

### Real charge date (`ChargeDate`)

- BOI descriptions have the real charge date inside them: `POS22MAY Spotify` → 22 May
- The CSV date is when the bank *posted* it, which can be a few days later
- `ChargeDate.find` reads the day and month after `POS` / `POSC`, takes the year from the posting date,
  and handles a December charge posted in January
- AIB descriptions have no date inside, so the posting date is used

### Enhanced engine, part 1

Changes from the naive engine:

- uses the real charge date instead of the posting date
- allows one gap to be off, as long as there are at least 3 payments

**On 12 months of synthetic data (with 0–3 day posting delays):**

| Engine | Precision | Recall | F1 |
| --- | --- | --- | --- |
| Naive | 0.0 | 0.0 | 0.0 |
| Enhanced | 1.0 | 1.0 | 1.0 |

No false positives: the barber and random shops were still ignored.
Limitation: the synthetic subscriptions all have the date in the description (BOI style).

**On own BOI statement (Nov 2025 – Sep 2026):**

| Engine | Found | Precision | Recall |
| --- | --- | --- | --- |
| Naive | Zenimax, VESTA \*EIR | 1.00 | 0.50 |
| Enhanced | Spotify, Zenimax, VESTA \*EIR, Darouiche H | 0.75 | 0.75 |

- Spotify is now found, because the real charge dates give exact monthly gaps
- **Darouiche H** is a false positive: a shop paid twice, 6 days apart, wrongly flagged as weekly.
  With only 2 payments, a coincidence looks like a pattern
- **Fix:** weekly now needs at least 3 payments. Re-run on own BOI statement:
  Spotify, Zenimax, VESTA *EIR found, no false positives → precision 1.00, recall 0.75



- Microsoft is still missed (price change, two charges on one day)
- Shows the precision vs recall trade-off: more flexible rules catch more real subscriptions
  but let in more false positives


### Fuzzy matching (#22)

- Added `FuzzyMatcher` using Jaro-Winkler similarity from Apache Commons Text, with a cut-off of 0.9.
- `EnhancedDetector` now puts merchant names that are nearly the same into one group, e.g. `BORD GAIS ENERGY` and `BORD GAIS ENERG` (BOI cuts descriptions off at 20 characters).
- New test `groupsNamesThatAreNearlyTheSame` was red before the change and green after.

| Data | Engine | Precision | Recall | F1 |
|------|--------|-----------|--------|----|
| Synthetic, with posting delays | Enhanced | 1.00 | 1.00 | 1.00 |
| Own BOI statement | Enhanced | 1.00 | 0.75 | 0.86 |

- Results are the same as before. My BOI statement doesn't have names that get cut off differently, so fuzzy matching doesn't change anything there. It should help more on longer exports and other banks.
- Microsoft is still missed, planned for Sprint 4.

**Next ideas:**

- Lower confidence when there are only 2 payments

---

## Sprint 4 (28 Dec 2026 – 10 Jan 2027)

**Goal:** price changes (#29), a smarter confidence score (#30) and alerts (#10, #11, #12).

### Price changes and double charges (#29)

- I thought Microsoft was missed because the price went up, but €11.99 → €12.99 is only about 8%, so it passed the 10% check
- The real reason was two charges on the same day, which made extra bad gaps
- **First idea:** skip any gap of 0 days. This found Microsoft but gave 3 false positives, because a shop paid twice in one day looked monthly
- **Fix:** if the same amount is charged twice on one day, only keep one
- One price change over 10% is now allowed, but only with at least 4 payments. With 3, Leap Card top-ups were flagged as weekly
- The newest price is shown, not the first one

| Data | Engine | Precision | Recall | F1 |
| --- | --- | --- | --- | --- |
| Synthetic, with posting delays | Enhanced | 1.00 | 1.00 | 1.00 |
| Own BOI statement, before | Enhanced | 1.00 | 0.75 | 0.86 |
| Own BOI statement, after | Enhanced | 1.00 | 1.00 | 1.00 |

- Limitation: this is only 4 subscriptions on one statement, and the rules were adjusted using it, so it needs testing on statements the engine hasn't seen
- Limitation: the synthetic data has no price rises or double charges yet

---

## Open questions

- Should the ML classifier be a "Should have" for the AI part of the course? 
- Is PDF support worth adding later?
- Ethics application: still to submit
- Add AIB-style subscriptions (no date in the description) to the generator, to test the "one late gap" rule
