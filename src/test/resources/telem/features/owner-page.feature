# The owner page (GET /owners/{ownerId}) shows the owner's details and, for each pet,
# its name, birth date, age and type. The age is worked out on the day the page is
# opened: whole years from the first birthday on, whole months before it, nothing when
# the birth date is unknown or still to come. The words come from the person's language.
#
# The day is set by each scenario, through the clock the controller is given, and every
# expected value is written out here. The owner store and the clock are fakes; the
# controller, the Thymeleaf template and the message bundles are the real ones.
#
# Intent: .foundry/changes/CHG-0002/intent.yaml (REQ-01, REQ-02)
# Ticket: .foundry/changes/CHG-0002/sources/ticket.md
# The age line itself was specified by .foundry/changes/CHG-0001/intent.yaml
Feature: The owner page shows each pet's age on the day it is opened

  # The happy path owns everything the page shows for one owner and one pet, and both
  # reads of the owner store: the controller loads the owner once for the model
  # attribute and once more for the page.
  Rule: A person sees the owner's details and each pet's age in whole years

    Scenario: A person opens the page of an owner whose old cat is sixteen
      Given the day is 2026-11-28
      And the person has not chosen a language, so the page is in English
      And the owner store holds owner 1:
        | First name | George             |
        | Last name  | Franklin           |
        | Address    | 110 W. Liberty St. |
        | City       | Madison            |
        | Telephone  | 6085551023         |
      And owner 1 has the cat Leo, born 2010-09-07, his sixteenth birthday was in September
      When a person opens the owner page of owner 1
      Then the owner's details are shown as:
        | Name      | George Franklin    |
        | Address   | 110 W. Liberty St. |
        | City      | Madison            |
        | Telephone | 6085551023         |
      And the page lists the pets, in this order: Leo
      And the pet Leo is shown as:
        | Name       | Leo        |
        | Birth Date | 2010-09-07 |
        | Age        | 16 years   |
        | Type       | cat        |
      And no visits are shown for any pet
      And the owner store was read for owner 1 twice, and found it both times [read-owner, read-owner]

  # A birthday counts from its own day. The day before, the pet is still the age it was.
  # Every scenario below reads the owner twice, as the happy path claims; the named
  # default claims those reads so each scenario states only what it is about.
  Rule: Years are counted from the birthday itself, not before it

    Background:
      Given the day is 2026-11-28
      And the person has not chosen a language, so the page is in English
      And the owner store holds owner 1, George Franklin
      And the owner page's reads of owner 1 are claimed by the default "owner-page-reads"

    Scenario: A pet whose birthday is tomorrow is shown one year younger
      Given owner 1 has the cat Tom, born 2010-11-29, the day after the day of the scenario
      When a person opens the owner page of owner 1
      Then the pet Tom is shown as:
        | Name       | Tom        |
        | Birth Date | 2010-11-29 |
        | Age        | 15 years   |
        | Type       | cat        |

    Scenario: A pet whose birthday is today is shown at its new age
      Given owner 1 has the cat Tom, born 2010-11-28, sixteen years before the day of the scenario
      When a person opens the owner page of owner 1
      Then the pet Tom is shown as:
        | Name       | Tom        |
        | Birth Date | 2010-11-28 |
        | Age        | 16 years   |
        | Type       | cat        |

    Scenario: A pet that is one year old today is shown as 1 year
      Given owner 1 has the dog Rex, born 2025-11-28, exactly one year before the day
      When a person opens the owner page of owner 1
      Then the pet Rex is shown as:
        | Name       | Rex        |
        | Birth Date | 2025-11-28 |
        | Age        | 1 year     |
        | Type       | dog        |

    Scenario: A pet whose first birthday is tomorrow is shown in months
      Given owner 1 has the dog Rex, born 2025-11-29, one day short of one year
      When a person opens the owner page of owner 1
      Then the pet Rex is shown as:
        | Name       | Rex        |
        | Birth Date | 2025-11-29 |
        | Age        | 11 months  |
        | Type       | dog        |

  # Under one year the age is in whole months. A month counts from the same day of the
  # month; the day before, it does not count yet.
  Rule: Under one year, the age is shown in whole months

    Background:
      Given the day is 2026-11-28
      And the person has not chosen a language, so the page is in English
      And the owner store holds owner 1, George Franklin
      And the owner page's reads of owner 1 are claimed by the default "owner-page-reads"

    Scenario: A pet born in March is shown as eight months old
      Given owner 1 has the hamster Basil, born 2026-03-15, eight months and thirteen days before the day
      When a person opens the owner page of owner 1
      Then the pet Basil is shown as:
        | Name       | Basil      |
        | Birth Date | 2026-03-15 |
        | Age        | 8 months   |
        | Type       | hamster    |

    Scenario: A pet that is one month old today is shown as 1 month
      Given owner 1 has the bird Pip, born 2026-10-28, exactly one month before the day
      When a person opens the owner page of owner 1
      Then the pet Pip is shown as:
        | Name       | Pip        |
        | Birth Date | 2026-10-28 |
        | Age        | 1 month    |
        | Type       | bird       |

    Scenario: A pet one day short of one month is shown as 0 months
      Given owner 1 has the bird Pip, born 2026-10-29, one day short of one month
      When a person opens the owner page of owner 1
      Then the pet Pip is shown as:
        | Name       | Pip        |
        | Birth Date | 2026-10-29 |
        | Age        | 0 months   |
        | Type       | bird       |

    Scenario: A pet born this month is shown as 0 months
      Given owner 1 has the bird Pip, born 2026-11-01, under one month old
      When a person opens the owner page of owner 1
      Then the pet Pip is shown as:
        | Name       | Pip        |
        | Birth Date | 2026-11-01 |
        | Age        | 0 months   |
        | Type       | bird       |

    Scenario: A pet born today is shown as 0 months
      Given owner 1 has the bird Pip, born 2026-11-28, the day of the scenario
      When a person opens the owner page of owner 1
      Then the pet Pip is shown as:
        | Name       | Pip        |
        | Birth Date | 2026-11-28 |
        | Age        | 0 months   |
        | Type       | bird       |

  # The page shows every pet the owner store gives, in the order it gives them: by name,
  # as the owner's pets are mapped. Each pet has its own age.
  Rule: The page lists every pet of the owner, in name order

    Background:
      Given the day is 2026-11-28
      And the person has not chosen a language, so the page is in English
      And the owner store holds owner 1, George Franklin
      And the owner page's reads of owner 1 are claimed by the default "owner-page-reads"

    Scenario: Several pets are listed in name order, each with its own age
      Given owner 1 has the cat Leo, born 2010-09-07, added first but listed second
      And owner 1 has the hamster Basil, born 2026-03-15, under one year old
      When a person opens the owner page of owner 1
      Then the page lists the pets, in this order: Basil, Leo
      And the pet Basil is shown as:
        | Name       | Basil      |
        | Birth Date | 2026-03-15 |
        | Age        | 8 months   |
        | Type       | hamster    |
      And the pet Leo is shown as:
        | Name       | Leo        |
        | Birth Date | 2010-09-07 |
        | Age        | 16 years   |
        | Type       | cat        |

    Scenario: An owner with no pets is shown with an empty pet list
      Given owner 1 has no pets, so the page has no age to show
      When a person opens the owner page of owner 1
      Then the page lists no pets

  # A pet born on 29 February has no birthday in a common year. Its first year is
  # complete on 1 March, not on 28 February.
  Rule: A pet born on 29 February turns one on 1 March of a common year

    Background:
      Given the person has not chosen a language, so the page is in English
      And the owner store holds owner 1, George Franklin
      And owner 1 has the lizard Leap, born 2024-02-29, on a leap day
      And the owner page's reads of owner 1 are claimed by the default "owner-page-reads"

    Scenario: On 28 February of the next year the leap-day pet is shown in months
      Given the day is 2025-02-28, the last day of February in a common year
      When a person opens the owner page of owner 1
      Then the pet Leap is shown as:
        | Name       | Leap       |
        | Birth Date | 2024-02-29 |
        | Age        | 11 months  |
        | Type       | lizard     |

    Scenario: On 1 March of the next year the leap-day pet is shown as 1 year
      Given the day is 2025-03-01, the day after the last day of February
      When a person opens the owner page of owner 1
      Then the pet Leap is shown as:
        | Name       | Leap       |
        | Birth Date | 2024-02-29 |
        | Age        | 1 year     |
        | Type       | lizard     |

  # When there is no age to give, the Age line is left empty and the rest of the page
  # is shown as usual (AC-05).
  Rule: Without a birth date, or with one still to come, the Age line is empty

    Background:
      Given the day is 2026-11-28
      And the person has not chosen a language, so the page is in English
      And the owner store holds owner 1, George Franklin
      And the owner page's reads of owner 1 are claimed by the default "owner-page-reads"

    Scenario: A pet with no birth date and a pet born tomorrow have empty Age lines
      Given owner 1 has the snake Nobody, whose birth date is not known
      And owner 1 has the snake Soon, born 2026-11-29, one day after the day
      And owner 1 has the cat Leo, born 2010-09-07, so the rest of the page has an age to show
      When a person opens the owner page of owner 1
      Then the page lists the pets, in this order: Leo, Nobody, Soon
      And the pet Leo is shown as:
        | Name       | Leo        |
        | Birth Date | 2010-09-07 |
        | Age        | 16 years   |
        | Type       | cat        |
      And the pet Nobody is shown as:
        | Name       | Nobody |
        | Birth Date |        |
        | Age        |        |
        | Type       | snake  |
      And the pet Soon is shown as:
        | Name       | Soon       |
        | Birth Date | 2026-11-29 |
        | Age        |            |
        | Type       | snake      |

  # Each bundle under src/main/resources/messages/ gives the labels and the year and
  # month forms in its own words; messages_en is empty and falls back to the base
  # bundle. The language is chosen with ?lang=. Farsi shows the numbers in Persian
  # digits, because the bundle's {0} is formatted for the Farsi locale.
  Rule: The labels and the age are in the person's language

    Background:
      Given the day is 2026-11-28
      And the owner store holds owner 1, George Franklin
      And owner 1 has the cat Leo, born 2010-09-07, so the age is in years
      And owner 1 has the hamster Basil, born 2026-03-15, so the age is in months
      And the owner page's reads of owner 1 are claimed by the default "owner-page-reads"

    Scenario Outline: A person reading in <lang> sees the labels and both ages in that language
      Given the person reads the page in the language "<lang>"
      When a person opens the owner page of owner 1
      Then the page lists the pets, in this order: Basil, Leo
      And the pet Leo is shown as:
        | <name label>  | Leo        |
        | <birth label> | 2010-09-07 |
        | <age label>   | <years>    |
        | <type label>  | cat        |
      And the pet Basil is shown as:
        | <name label>  | Basil      |
        | <birth label> | 2026-03-15 |
        | <age label>   | <months>   |
        | <type label>  | hamster    |

      Examples:
        | lang | name label | birth label         | age label | type label | years    | months    |
        | en   | Name       | Birth Date          | Age       | Type       | 16 years | 8 months  |
        | de   | Name       | Geburtsdatum        | Alter     | Typ        | 16 Jahre | 8 Monate  |
        | es   | Nombre     | Fecha de nacimiento | Edad      | Tipo       | 16 años  | 8 meses   |
        | fa   | نام        | تاریخ تولد          | سن        | نوع        | ۱۶ سال   | ۸ ماه     |
        | hi   | नाम        | जन्म तिथि           | आयु       | प्रकार     | 16 वर्ष  | 8 महीने   |
        | ja   | 名前       | 生年月日            | 年齢      | 種類       | 16歳     | 8か月     |
        | ko   | 이름       | 생년월일            | 나이      | 종류       | 16세     | 8개월     |
        | pt   | Nome       | Data de nascimento  | Idade     | Tipo       | 16 anos  | 8 meses   |
        | ru   | Имя        | Дата рождения       | Возраст   | Тип        | 16 лет   | 8 месяцев |
        | tr   | İsim       | Doğum Tarihi        | Yaş       | Tür        | 16 yaş   | 8 aylık   |

  # Some bundles choose the word by the number: one year, two years; in Russian also
  # 2 to 4 and 5 to 20, and again from 21. One row per choice each bundle makes.
  # The Russian year forms stop at 35: from 36 on every number gets "лет", so 41 reads
  # "41 лет" where Russian says "41 год". The row pins what the page shows today.
  Rule: Each bundle picks the singular or plural form its words need

    Background:
      Given the day is 2026-11-28
      And the owner store holds owner 1, George Franklin
      And the owner page's reads of owner 1 are claimed by the default "owner-page-reads"

    Scenario Outline: In <lang>, a pet born <born> is shown as <shown>
      Given the person reads the page in the language "<lang>"
      And owner 1 has the cat Tom, born <born>
      When a person opens the owner page of owner 1
      Then the pet Tom is shown as:
        | <name label>  | Tom     |
        | <birth label> | <born>  |
        | <age label>   | <shown> |
        | <type label>  | cat     |

      Examples: English, from the base bundle
        | lang | name label | birth label | age label | type label | born       | shown    |
        | en   | Name       | Birth Date  | Age       | Type       | 2026-11-01 | 0 months |
        | en   | Name       | Birth Date  | Age       | Type       | 2026-10-28 | 1 month  |
        | en   | Name       | Birth Date  | Age       | Type       | 2026-09-28 | 2 months |
        | en   | Name       | Birth Date  | Age       | Type       | 2025-11-28 | 1 year   |
        | en   | Name       | Birth Date  | Age       | Type       | 2024-11-28 | 2 years  |

      Examples: German
        | lang | name label | birth label  | age label | type label | born       | shown    |
        | de   | Name       | Geburtsdatum | Alter     | Typ        | 2026-11-01 | 0 Monate |
        | de   | Name       | Geburtsdatum | Alter     | Typ        | 2026-10-28 | 1 Monat  |
        | de   | Name       | Geburtsdatum | Alter     | Typ        | 2026-09-28 | 2 Monate |
        | de   | Name       | Geburtsdatum | Alter     | Typ        | 2025-11-28 | 1 Jahr   |
        | de   | Name       | Geburtsdatum | Alter     | Typ        | 2024-11-28 | 2 Jahre  |

      Examples: Spanish
        | lang | name label | birth label         | age label | type label | born       | shown   |
        | es   | Nombre     | Fecha de nacimiento | Edad      | Tipo       | 2026-11-01 | 0 meses |
        | es   | Nombre     | Fecha de nacimiento | Edad      | Tipo       | 2026-10-28 | 1 mes   |
        | es   | Nombre     | Fecha de nacimiento | Edad      | Tipo       | 2026-09-28 | 2 meses |
        | es   | Nombre     | Fecha de nacimiento | Edad      | Tipo       | 2025-11-28 | 1 año   |
        | es   | Nombre     | Fecha de nacimiento | Edad      | Tipo       | 2024-11-28 | 2 años  |

      Examples: Portuguese
        | lang | name label | birth label        | age label | type label | born       | shown   |
        | pt   | Nome       | Data de nascimento | Idade     | Tipo       | 2026-11-01 | 0 meses |
        | pt   | Nome       | Data de nascimento | Idade     | Tipo       | 2026-10-28 | 1 mês   |
        | pt   | Nome       | Data de nascimento | Idade     | Tipo       | 2026-09-28 | 2 meses |
        | pt   | Nome       | Data de nascimento | Idade     | Tipo       | 2025-11-28 | 1 ano   |
        | pt   | Nome       | Data de nascimento | Idade     | Tipo       | 2024-11-28 | 2 anos  |

      Examples: Hindi, where only the month form changes with the number
        | lang | name label | birth label | age label | type label | born       | shown    |
        | hi   | नाम        | जन्म तिथि   | आयु       | प्रकार     | 2026-11-01 | 0 महीने  |
        | hi   | नाम        | जन्म तिथि   | आयु       | प्रकार     | 2026-10-28 | 1 महीना  |
        | hi   | नाम        | जन्म तिथि   | आयु       | प्रकार     | 2026-09-28 | 2 महीने  |
        | hi   | नाम        | जन्म तिथि   | आयु       | प्रकार     | 2025-11-28 | 1 वर्ष   |
        | hi   | नाम        | जन्म तिथि   | आयु       | प्रकार     | 2024-11-28 | 2 वर्ष   |

      Examples: Russian
        | lang | name label | birth label   | age label | type label | born       | shown      |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 2026-11-01 | 0 месяцев  |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 2026-10-28 | 1 месяц    |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 2026-09-28 | 2 месяца   |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 2026-06-28 | 5 месяцев  |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 2025-11-28 | 1 год      |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 2024-11-28 | 2 года     |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 2021-11-28 | 5 лет      |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 2005-11-28 | 21 год     |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 2004-11-28 | 22 года    |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 2001-11-28 | 25 лет     |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 1995-11-28 | 31 год     |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 1994-11-28 | 32 года    |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 1991-11-28 | 35 лет     |
        | ru   | Имя        | Дата рождения | Возраст   | Тип        | 1985-11-28 | 41 лет     |

  # The page needs an owner the store holds. A missing owner, a store that fails and a
  # path that is not a number are refused before any age is worked out.
  Rule: Without an owner to show, no page is shown

    Background:
      Given the day is 2026-11-28
      And the person has not chosen a language, so the page is in English

    Scenario: A person opens the page of an owner the store does not hold
      Given the owner store holds no owner 99, nor any other owner
      When a person opens the owner page of owner 99
      Then the page is not shown, because the request failed with IllegalArgumentException "Owner not found with id: 99. Please ensure the ID is correct and the owner exists in the database."
      And the owner store was read for owner 99 once, and did not find it

    Scenario: A person opens the page while the owner store is failing
      Given the owner store holds owner 1, George Franklin
      And owner 1 has the cat Leo, born 2010-09-07, so there would be an age to show
      And the owner store fails on its first read
      When a person opens the owner page of owner 1
      Then the page is not shown, because the request failed with DataAccessResourceFailureException "TELEM FakeOwnerRepository: call 1 of findById failed, as the scenario asked"
      And the owner store was read for owner 1 once, and failed

    Scenario: A person opens an owner page whose ID is not a number
      Given the owner store holds owner 1, George Franklin, so a store with owners is not the reason
      When a person opens the owner page at "/owners/abc"
      Then the page is not shown, and the answer is HTTP 400 with an empty body
