# EatMe MVP specification

This document consolidates decisions from the EatMe MVP discussions. The
original finalized specification was prepared as a separate Markdown download;
this is a reconstruction from the accessible discussion. Where an earlier
decision was deferred in the later MVP scope, its later scope is noted below.

## Purpose and scope

EatMe is an Android food tracker. A user can add food, see what needs attention,
and receive an expiry reminder. The MVP is usable offline, with persistent
local storage.

The MVP includes adding, editing and deleting food; viewing inventory by expiry;
marking food consumed; and basic reminders. Backend synchronization,
consumed-food history and restoration, missed reminder recovery, and advanced
settings were placed after the MVP in the later scope discussion.

## Food fields

| Field | Requirement |
| --- | --- |
| Name | Required |
| Expiry date | Required, entered manually |
| Quantity | Optional free text; blank becomes unspecified |
| Opened status | Optional: opened, unopened or unspecified |
| Storage location | Optional: Fridge, Freezer, Pantry or Other |
| Category | Optional predefined category; selected from a dropdown |

The category list discussed was Poultry, Red meat, Processed meat, Fish,
Shellfish, Pork, Eggs, Dairy, Fruit & vegetables, Prepared food and Other.
Category, storage and opened status are informational. They do not change
the expiry date automatically. Automatic expiry suggestions are deferred.
Items are added individually and have separate identifiers.

## Inventory

- Show active food in the following order: Expired, Expiring Today, Expiring
  Soon (one to three days away), and Fresh (more than three days away).
- Hide empty groups. Within each group sort by expiry date, then name
  alphabetically when dates match.
- Keep expired food visible until manually consumed or deleted. Calculate
  expiry status from the date.
- Warn about a potential duplicate when an active item has the same name and
  expiry date. Compare names without surrounding whitespace and without case
  sensitivity. The user may add it anyway or cancel.
- Permanently delete food only after the user confirms. Cancel its reminders.

When inventory is empty, show an invitation to add the first food item.

## Screens and reminders

The three MVP screens are Home / Inventory, Add / Edit Food, and Food Details.
Food Details offers edit, consume and delete actions. Settings and a separate
history screen are outside the MVP.

Send one reminder per eligible active, unconsumed item at 9:00 AM device-local
time, one calendar day before expiry. Tapping it opens that item's details.
The scope discussion also calls for reminders to be restored after a phone
restart. An earlier decision selected Android notification groups for multiple
alerts; grouping was later classified as optional polish. Undo was also deferred
to optional polish.

An earlier discussion agreed that consumed items can eventually be restored
from history and that restoration permits a fresh reminder. The behavior when
the calculated reminder time has already passed was left unresolved. The later
MVP scope deferred history and restoration, so this edge case needs a decision
before that feature is implemented.

## Acceptance checks

- The user can add, edit, consume and permanently delete an item.
- Required fields are supplied and optional fields can be left unspecified.
- Duplicate items remain separate after the user chooses to add one anyway.
- Inventory groups, sorting and the empty state follow the rules above.
- An eligible reminder uses the device's local date and opens the item.
- Inventory remains usable offline and survives app restarts.

Source discussions: [final MVP decisions](https://chatgpt.com/c/6ad2ceba-67f8-83e8-9cd3-c939ceeacd17)
and [earlier requirements](https://chatgpt.com/c/6ad21796-3cb8-83e8-9958-b9c4ae350bea).
