# CoinWatch

A cryptocurrency tracker for Android, built with Kotlin and the free CoinGecko API.

# Milestone 1 - CoinWatch (Unit 8)

## Table of Contents

1. [Overview](#Overview)
1. [Product Spec](#Product-Spec)
1. [Wireframes](#Wireframes)
1. [Milestone 2 - Build Sprint 1](#milestone-2---build-sprint-1-unit-9)
1. [Milestone 3 - Build Sprint 2](#milestone-3---build-sprint-2-unit-10)

## Overview

### Description

CoinWatch is a simple cryptocurrency tracker for Android. Users can browse a live list of the top cryptocurrencies, search for a coin, tap a coin to see its price chart and details, and long-press to pin favorites to the top of their list.

### App Evaluation

- **Category:** Finance
- **Mobile:** Users check prices on the go, and a quick-glance list with pinned favorites works best on a phone.
- **Story:** Lets casual investors and curious users track the coins they care about without a cluttered trading app.
- **Market:** Anyone interested in crypto, from beginners to hobby investors.
- **Habit:** Users open the app several times a day to check prices and how their favorites are moving.
- **Scope:** A V1 with the list, search, detail screen and favorites is buildable in 2 weeks. Price alerts and a portfolio tracker are stretch goals.

## Product Spec

### 1. User Features (Required and Optional)

Required Features:

- [x] **View a list of the top cryptocurrencies with live price and 24h % change**
- [x] **Search for a coin by name or symbol**
- [x] **Tap a coin to view a detail screen with a price chart and stats**
- [x] **Long-press a coin to pin/unpin it as a favorite**
- [x] **Pull to refresh prices**
- [x] **Consistent custom styling (dark theme, green/red price colors)**

Stretch Features:

- [ ] Price alerts when a coin moves above/below a target
- [ ] Portfolio tracker (enter how much you own, see total value)
- [x] Switch chart range (24h / 7d / 30d / 1y)
- [ ] Switch display currency (USD, EUR, etc.)

### 2. Chosen API(s)

- **CoinGecko API** (https://www.coingecko.com/en/api)
  - `GET /coins/markets`: coin list with price, 24h change, market cap and icon (home list, favorites)
  - `GET /search`: search coins by name or symbol (search)
  - `GET /coins/{id}`: coin description and stats (detail screen)
  - `GET /coins/{id}/market_chart`: price history (detail chart)

### 3. User Interaction

Required Feature

- **View coin list**
  - => User scrolls the RecyclerView of coins on the home screen
- **Search**
  - => User types in the search bar (text entry), and the list filters to matching coins
- **View coin details**
  - => User taps a coin (click), and the app navigates to the detail screen
- **Pin favorite**
  - => User long-presses a coin (long click), and it is pinned to the top with a star icon
- **Refresh**
  - => User pulls down on the list, and prices reload from the API

## Wireframes

<img src="wireframe.png" width=600>

### [BONUS] Digital Wireframes & Mockups

### [BONUS] Interactive Prototype

<br>

# Milestone 2 - Build Sprint 1 (Unit 9)

## Sprint Plan

Features assigned to each team member, with goal dates. Replace `Teammate A/B/C` with your group's names.

| Feature | Owner | Goal date | Status |
|---|---|---|---|
| Project setup (Gradle, dark theme, bottom navigation) | Teammate A | Nov 29 | ✅ Done |
| CoinGecko API client (`/coins/markets`, `/search`, `/coins/{id}`, `/market_chart`) | Teammate A | Nov 30 | ✅ Done |
| Home coin list (RecyclerView, icon, price, 24h % in green/red) | Teammate B | Dec 2 | ✅ Done |
| Pull to refresh + search bar filter on Home | Teammate B | Dec 3 | ✅ Done |
| Long-press to pin favorites + Favorites tab | Teammate C | Dec 4 | ✅ Done |
| Search tab (searches all coins on CoinGecko) | Teammate C | Dec 5 | ✅ Done |
| Detail screen (price chart, 24h/7d/30d/1y ranges, stats, description) | Teammate A | Dec 6 | ✅ Done |
| Price alerts (stretch) | Teammate B | Dec 13 | ⏳ Next sprint |
| Portfolio tracker (stretch) | Teammate C | Dec 13 | ⏳ Next sprint |
| Display currency switch (stretch) | Teammate A | Dec 13 | ⏳ Next sprint |

## GitHub Project board

<!-- TODO: Add a screenshot of your Project Board with the three milestones visible -->
<img src="YOUR_PROJECT_BOARD_IMAGE_URL" width=600>

## Issue cards

- Issues worked on this sprint: <!-- TODO: screenshot of the board filtered to this sprint's issues -->
  <img src="YOUR_SPRINT1_ISSUES_IMAGE_URL" width=600>
- Issues for the **next** sprint: <!-- TODO: screenshot of the next sprint's issues -->
  <img src="YOUR_SPRINT2_ISSUES_IMAGE_URL" width=600>

## Issues worked on this sprint

- Set up the Android project: Kotlin, Material 3 dark theme and bottom navigation (Home / Favorites / Search)
- Built the CoinGecko API client with coroutines and OkHttp, including a friendly message when the free API's rate limit is hit
- Home screen: top 100 coins in a RecyclerView with icon, name, symbol, price and 24h % change (green for up, red for down)
- Search bar on Home that filters the list as you type
- Pull to refresh on Home and Favorites
- Long-press any coin to pin or unpin it. Pinned coins get a ⭐, jump to the top of the list and are saved between app launches (SharedPreferences).
- Favorites tab showing only pinned coins
- Search tab that searches **every** coin on CoinGecko, not just the top 100. It waits until you stop typing before calling the API.
- Detail screen: a price chart drawn with a custom View (no library), 24h/7d/30d/1y range chips, market cap, 24h volume, rank, a description and a favorite button

<!-- TODO: Add a GIF showing the current build -->
<img src="YOUR_SPRINT1_GIF_URL" width=300>

<br>

# Milestone 3 - Build Sprint 2 (Unit 10)

## GitHub Project board

[Add screenshot of your Project Board with the updated status of issues for Milestone 3. Note that these should include the updated issues you worked on for this sprint and not be a duplicate of Milestone 2 Project board.] <img src="YOUR_WIREFRAME_IMAGE_URL" width=600>

## Completed user stories

- List the completed user stories from this unit
- List any pending user stories / any user stories you decided to cut
from the original requirements

[Add video/gif of your current application that shows build progress]
<img src="YOUR_WIREFRAME_IMAGE_URL" width=600>

## App Demo Video

- Embed the YouTube/Vimeo link of your Completed Demo Day prep video
