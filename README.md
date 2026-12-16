# trakt-average

Calculates the average of your rated episodes per season and per show on [Trakt](https://trakt.tv), and can write the season averages back as season ratings.

![A screenshot of 'trakt-average' in action](docs/screenshot.png)

## Why

Every time I watch something and it gets scrobbled to Trakt, I rate the episode. Trakt doesn't use those ratings to calculate a season or show rating, so I'd have to rate those separately, again. This tool does the math for me.

(Written in Java because mine was getting rusty. Maybe I'll rewrite it in another language later.)

## Quick start

1. Install it, either with Homebrew (also installs Java)

   ```
   brew tap engeld/trakt-average https://github.com/engeld/trakt-average
   brew install trakt-average
   ```

   and run `traktaverage` instead of `java -jar ...` below, or download the jar from the [latest release](../../releases/latest), or build it yourself (see [Development](#development)).
2. [Configure](#configuration) your Trakt Client ID.
3. Run it:

   ```
   java -jar traktaverage-*.jar
   ```

On first run you're asked to authorize the app on trakt.tv. The tokens are stored in the config file (mode `600`) and refreshed automatically.

## Configuration

Create your own API app at <https://app.trakt.tv/settings/apps/api/new> with redirect URI `urn:ietf:wg:oauth:2.0:oob` and no extra permissions. New apps only get a **Client ID**, which is all this tool needs: it signs in with the device-code flow against `auth.trakt.tv`.

Provide the Client ID as environment variable `TRAKT_CLIENT_ID` or in `~/.config/traktaverage/app.properties` (see `app.properties.example`):

| Setting | Purpose |
| --- | --- |
| `CLIENT_ID` / `TRAKT_CLIENT_ID` | Required. Public, but you have to provide it. |
| `CLIENT_SECRET` / `TRAKT_CLIENT_SECRET` | Optional, only for apps created before Trakt dropped secrets. |
| `-Dapp.properties=<path>` / `TRAKT_CONFIG=<path>` | Use a different config file location. |

Environment variables take precedence over the file.

## Usage

```
java -jar traktaverage-*.jar [options]
```

| Option | Description |
| --- | --- |
| `--format table\|json` | Output format, default `table`. JSON goes to stdout only (prompts and warnings go to stderr), so it can be piped. |
| `--show TITLE` | Only shows whose title contains TITLE (case-insensitive). Also skips loading season details for all other shows, so it is much faster. |
| `--no-episodes` | Only list seasons and shows, not every rated episode (table output). |
| `--sync-seasons` | Preview setting each season's Trakt rating to its rounded average (preview goes to stderr). |
| `--sync-shows` | Same for shows: preview setting each show's Trakt rating to the average of all its episodes. |
| `--min-complete FRACTION` | With `--sync-*`: sync once this share of the episodes is rated, e.g. `0.8` or `80%`. Default `1` (every episode). The average is then taken over the rated episodes. |
| `--apply` | With `--sync-seasons` and/or `--sync-shows`: actually write the ratings to Trakt. |
| `--check` | Verify the configuration and login: prints the config file, the Trakt account and how long the token is valid, then exits. |
| `--help` | Show usage. |

For every show the report lists, per season and for the whole show, the number of rated episodes out of all episodes (`6/18`), the calculated average (two decimals) and the rating currently on Trakt. The show average is taken over all rated episodes, not over the season averages.

### Writing ratings back

`--sync-seasons` only considers seasons where **every** episode is rated (unaired episodes count towards the total; lower the bar with `--min-complete`) and skips specials. `--sync-shows` only considers shows where every episode is rated; the show rating is the average over all its episodes, not over the season ratings. The new rating is the average rounded half up to 1-10; seasons and shows that already have that rating are left alone. Nothing is written without `--apply`.

Ratings are fetched page by page, and requests rejected by Trakt's rate limit (HTTP 429) are retried after the `Retry-After` delay.

## Development

Requires JDK 11+ and Maven.

```
mvn package        # build and test, produces target/traktaverage-*.jar
mvn test           # tests only
```

### Releases

Every code change (`src/` or `pom.xml`) pushed to `master` that passes the tests is published automatically as a new [release](../../releases) with the runnable jar attached. The same workflow points `Formula/trakt-average.rb` (the Homebrew formula) at the new jar. Pull requests are built and tested too; their jar is available as the `traktaverage-jar` workflow artifact.

### Commit messages and changelog

Commits follow [Conventional Commits](https://www.conventionalcommits.org): `feat:`, `fix:`, `perf:`, `refactor:`, `test:`, `docs:`, `build:`/`deps:`, `ci:` or `chore:`, optionally with a scope (`fix(auth): ...`) and `!` for breaking changes (`feat!: ...`). The release workflow turns them into the release notes and into [`CHANGELOG.md`](CHANGELOG.md) using [git-cliff](https://git-cliff.org) (configured in `cliff.toml`). `CHANGELOG.md` is generated, don't edit it by hand. Commits without a prefix still show up under "Other". Dependabot opens weekly update PRs (grouped, see `.github/dependabot.yml`) titled `build(deps): ...` for Maven and `ci(deps): ...` for GitHub Actions, so they land in the changelog under "Build and dependencies" and "CI".
