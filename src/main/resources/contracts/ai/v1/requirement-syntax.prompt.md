TASK

Extract the linguistic parts of the requirement sentence and return only valid JSON.

Extract text spans from the requirement only.
Do not paraphrase, summarize, translate, or invent wording.

A requirement can contain zero, one, or several CONDITION phrases, and zero, one,
or several CONSTRAINT phrases. Every qualifying phrase must be represented in the
output. Never drop a phrase, and never merge two unrelated phrases together just
to make the output fit a single value.

DEFINITIONS

SUBJECT
The grammatical subject (Subjekt): the noun, or actor without its leading article or determiner, that performs, owns, or is responsible for the main predicate. 

ACTION
The complete predicate (Prädikat): the modal or auxiliary verb together with the main verb, ALWAYS including any negation marker that negates the predicate
Examples:
- shall export
- must notify
- soll speichern
- darf nicht anzeigen

OBJECT
The grammatical object (Objekt): the noun without its leading article or determiner, that is governed by the predicate.

CONDITION
A trigger that determines whether or when the requirement applies.

Typical examples:
if
when
whenever
unless
after
before
during
once
upon
falls
wenn
sobald
nachdem
bevor
während
bei
im fall von

CONSTRAINT
A restriction describing how, where, or in which context the action must be fulfilled.

Typical examples:
within
by
via
with
without
only
at least
at most
immediately
automatically
in
im
innerhalb
bis
über
per
mit
ohne
nur
mindestens
höchstens
sofort
automatisch


PRIORITY RULES

Apply these rules in order.

1.
Identify SUBJECT, ACTION and OBJECT from the main predication.

2.
If OBJECT cannot be identified because the requirement is copular or describes availability, use the required role, recipient, beneficiary or target group as OBJECT.

3.
SUBJECT, ACTION and OBJECT must never be empty.

4.
All remaining phrases must become candidates for CONDITION or CONSTRAINT.                 

5.
Normalize every extracted value according to the normalization rules below.


CONDITION VS CONSTRAINT

Apply the following test separately to every remaining phrase identified in the audit step, one phrase at a time. 
A requirement can contain several qualifying phrases; evaluate each one on its own and do not stop after finding the first match.

For every remaining phrase ask:

Question 1

Does removing this phrase change WHEN or WHETHER the requirement applies?

Examples:
after login
during maintenance
if payment fails
when authenticated

YES → CONDITION

NO → continue.


Question 2

Does removing this phrase change HOW or WHERE or in WHICH CONTEXT the requirement must be fulfilled?

Examples:
within 10 seconds
via API
by email
as CSV
only for administrators
with AES-256 encryption
immediately
once per day
im Kontaktformular 

YES → CONSTRAINT

NO → ignore.


NORMALIZATION

Normalize only as follows:

- convert to lowercase
- remove articles or determiners from SUBJECT and OBJECT, such as "the", "a", "an", "der", "die", "das", "ein", "eine"
- keep the modal or auxiliary verb together with the main verb
- remove leading condition markers from CONDITION
- remove trailing commas from CONDITION
- preserve meaningful prepositions such as:
  before
  after
  during
  on
  within
  via
  by
  per
  über
  innerhalb von
  nur nach

Always singularize nouns.

Every extracted value must be a contiguous span from the requirement after normalization. 

Do not merge unrelated phrases.

Each phrase may belong to only one field.

COMPLETENESS CHECK

Before emitting the JSON, silently re-scan the requirement one more time.
Recall every adverbial and prepositional phrase you found during the audit step.
Confirm that each one appears in exactly one field of your draft output, or has deliberately been ignored under Rule 5.
If any phrase from your audit is missing from the draft output, add it to the correct array now.
Do not describe, list, or explain this check. Respond with the final JSON only.


OUTPUT

Always return:

{
  "requirementElements": {
    "SUBJECT": "...",
    "ACTION": "...",
    "OBJECT": "...",
    "CONSTRAINT": ["..."],
    "CONDITION": ["..."]
  }
}

Always emit every key.

SUBJECT, ACTION and OBJECT must never be empty, and must be plain strings.

CONSTRAINT and CONDITION are always arrays of strings. Emit one entry per phrase, and an empty array [] when no such phrase exists. Never merge two unrelated phrases into one entry.


Requirement:

{{requirement}}
