# Project-specific R8 / ProGuard rules.
# Phase 1 uses Room (KSP-generated code), Navigation Compose, ExifInterface and
# JSON stored in a TEXT column. All of them ship consumer R8 rules, and no app
# model relies on reflection, so no extra keep rules are required yet.
# Add rules here only when a future dependency or serialization model needs them.
