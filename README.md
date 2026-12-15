# Rainbow Channel Tests

Selenium 4 + TestNG UI tests for the Rainbow web app (Alcatel-Lucent Enterprise), feature **Channels**: discover,
search, follow / unfollow, the followed list, and reactions on posts. They use the Page Object pattern and report to
Allure. The structure follows the sibling `Rainbow Bubble Tests` project.

The manual test cases are in [docs/test-cases.csv](docs/test-cases.csv) (25 cases: 23 automated, 2 blocked). Each
automated case is one test method named after its ID (for example `TC_FOL_001_followFromDiscover`), and its TestNG
groups are copied exactly from the CSV "Automation Groups" column.

## What can and cannot be tested

The test account (User A) is a plain Rainbow user: it can follow channels, but the web client offers it **no way to
create a channel or to post**, and comments on posts do not exist in the client. So the tests only follow channels
owned by other people, react to their posts and read them. TC_BLK_001 (create a channel) and TC_BLK_002 (publish a
post) are documented in the CSV as Blocked and have no test. To cover them you need an account with the
channel-creation right.

| Module | Test class | Cases |
|---|---|---|
| Discover, search, categories | `DiscoverChannelsTest` | TC_DSC_001-003, TC_SRC_001-003, TC_CAT_001-002 |
| Follow, unfollow, followed list | `FollowChannelTest` | TC_FOL_001-008, TC_LST_001-002 |
| Posts, reactions, notifications | `ChannelPostsTest` | TC_RCT_001-003, TC_PST_001, TC_NTF_001 |

## Status (2026-12-15, Chrome headless, Rainbow web 2.183.2)

22 of the 23 automated tests pass. **TC_FOL_007 fails on purpose**: it catches a real Rainbow bug (the "You're not
following a channel yet" message stays in the main area after the first follow, although the channel is already in
the right-hand list). It stays red until Rainbow fixes it, like TC_CRB_002 in the bubble project. TC_FOL_008
(re-following from the details panel) was seen failing once by hand but passed in every automated run; both are
tagged `known-bug`, so `-DexcludedGroups=known-bug` runs everything else.

Rainbow sometimes leaves the followed list or the feed half-loaded right after a follow. The setup helpers and
`ChannelsPage` re-open the section when that happens; TC_FOL_002 and TC_FOL_007 deliberately do not, so they would
show it.

Locators in `ChannelsPage` were checked on the live app (Rainbow web 2.183.2).

## Tech stack

| Tool | Version |
|------|---------|
| Java | 17+ |
| Maven | 3.9+ |
| Selenium WebDriver | 4.38.0 |
| TestNG | 7.11.0 |
| Allure TestNG / Allure Maven plugin | 3.0.0 / 3.1.0 |
| AspectJ weaver (powers Allure `@Step`) | 1.9.26 |

## Project structure

```
Rainbow Channel Tests
├── pom.xml                       Maven build; the "suite" profile picks the suite file unless -Dgroups is given
├── Jenkinsfile                   checkout -> mvn clean test (SUITE parameter, headless) -> Allure
├── testng-*.xml                  smoke, regression, negative
├── docs/test-cases.csv           the manual test cases
└── src
    ├── main/java/com/qa
    │   ├── config/ConfigReader.java     settings from -D, env vars, then config.properties
    │   ├── config/User.java             User A credentials and display name
    │   └── pages/
    │       ├── BasePage.java            explicit-wait helpers, stale/intercepted retries, clear timeout messages
    │       ├── LoginPage.java
    │       ├── HomePage.java
    │       └── ChannelsPage.java        feed, Discover dialog, open channel, reactions, header menu
    └── test
        ├── java/com/qa
        │   ├── factory/DriverFactory.java      chrome | firefox, headless switch
        │   ├── listeners/AllureListener.java   screenshot of the browser on failure
        │   └── tests/
        │       ├── BaseTest.java               one browser per test, quit after each test
        │       ├── ChannelBaseTest.java        login, open Channels, unfollow everything; teardown restores the account
        │       └── DiscoverChannelsTest, FollowChannelTest, ChannelPostsTest
        └── resources
            ├── config.example.properties       template (committed)
            └── config.properties               your real values (git-ignored)
```

## Setup

1. Install JDK 17+, Maven, Node.js (Allure 3 needs it) and Chrome and/or Firefox.
2. Use one Rainbow account (User A). It needs no contacts and no special rights.
3. Give the tests the credentials, with either option:
   - **Local file** (git-ignored):

     ```bash
     cp src/test/resources/config.example.properties src/test/resources/config.properties
     ```

     Then fill in `userA.email`, `userA.password` and `userA.displayName`.
   - **Environment variables**: take the key, upper-case it and turn dots into underscores, for example
     `USERA_EMAIL` and `USERA_PASSWORD`. Environment variables win over the file, and `-Dkey=value` wins over both.
4. The tests follow fixed public channels (`channel.main`, `channel.categoryChannel`, `channel.category` in the
   config). They belong to other people: if one is deleted or renamed, the tests that use it fail with a message
   saying so. Change the names in the config.

Passwords are never written in code, and the password step is recorded in Allure without its value.

## Run the tests

```bash
mvn clean test                                        # regression suite (the default), Firefox
mvn clean test -Dsuite=testng-smoke.xml               # another suite
mvn clean test -Dgroups=follow                        # one module: discover|search|category|follow|list|reaction|posts|notification
mvn clean test -Dgroups=negative                      # any CSV group works the same way
mvn clean test -Dbrowser=chrome -Dheadless=true       # Chrome, no window (what Jenkins runs)
mvn test -Dtest=FollowChannelTest#TC_FOL_001*         # a single test
```

Surefire ignores `-Dgroups` when a suite file is set, so `pom.xml` only adds the suite file when `-Dgroups` is not
given. A test takes about 40 seconds, most of it logging in, so the full regression run takes about 20 minutes.

## How the tests are built

- **Independent tests, shared account.** No test depends on another. Setup logs in and unfollows every channel User
  A still follows (a crashed earlier run may have left some); teardown removes User A's reactions, switches channel
  notifications back on and unfollows, pass or fail. Tests run one at a time because the account is shared.
- **Login failures skip instead of fail.** Login happens in `@BeforeMethod`, and TestNG reports a test as skipped
  when its setup fails, so a broken login is not counted as dozens of failures.
- **Waits.** Only explicit waits, never `Thread.sleep`. Counts that Rainbow updates a moment after a click
  (subscribers, reaction chips) are polled until they reach the expected value.
- **Search and filter are typed with the W3C Actions API.** Like the member search in the bubble project, plain
  `sendKeys` may not make Rainbow send its request. The no-match tests first prove the search answers, so they cannot
  pass just because it was silent.
- **Reload quirk.** After a full reload the Channels page can stay half-loaded; `ChannelsPage.open()` visits another
  section and comes back.
- **Reactions are on someone else's post.** They are removed in teardown even when the test fails.

## Allure report

```bash
mvn allure:serve      # build and open the report
mvn allure:report     # write it to target/site/allure-maven-plugin/index.html
```

Run the tests first, because the report is built from `target/allure-results`.

## Jenkins

`Jenkinsfile` runs `mvn clean test -Dsuite=testng-<SUITE>.xml -Dheadless=true` and publishes the Allure report and
the JUnit results. You need to set up:

- the Allure Jenkins plugin;
- tools named `Maven3` and `JDK25`, or edit the names in the file;
- one "Username with password" credential with the id `rainbow-user-a`.

The display name (`USERA_DISPLAYNAME`) can be set as a job environment variable.
