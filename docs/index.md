<div class="eatme-hero" markdown="1">
  <p class="eatme-hero__eyebrow">OFFLINE-FIRST FOOD TRACKER</p>
  <h1>EatMe</h1>
  <p class="eatme-hero__tagline">Know what’s in your kitchen.<br>Know what expires next.</p>
  <p class="eatme-hero__description">A simple Android app for tracking food at home, built to work offline.</p>

[Explore the architecture](architecture.md){ .md-button .md-button--primary }

</div>

## Made for everyday kitchen use

<div class="eatme-cards">
  <article>
    <h3>Keep an inventory</h3>
    <p>Add, edit, consume, and delete food items. Keep each item separate, even when you have duplicates.</p>
  </article>
  <article>
    <h3>See what needs attention</h3>
    <p>Browse active food grouped as expired, expiring today, expiring soon, or fresh.</p>
  </article>
  <article>
    <h3>Get local reminders</h3>
    <p>Receive an on-device notification at 9:00 AM the day before an item expires.</p>
  </article>
</div>

## Designed to work offline

The MVP stores inventory on the device, so it remains available without a
network connection and after an app restart. A food item has a required name
and expiry date, plus optional quantity, category, storage location, and opened
status.

## How it fits together

The Android app, local database, and expiry reminders work together on the
device. See the [architecture overview](architecture.md) for the diagram and
component roles.
