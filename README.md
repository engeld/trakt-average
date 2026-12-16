# trakt-average

## Background

### History
Everytime I watch something and it gets scrobbled to [trakt](https://trakt.tv), I meticulously rate the item. So I was always annoyed when I finished watching a season or a show and it didn't use my rated episodes to calculate my season and/or show average rating - why should I have to rate this separately, again?

### How this works
It finds shows ~~where either a season or a show is completed~~ which has watched episodes and then calculates the average over those items. Then it prints out those averages. In a second step, those values will be written back to trakt to update the season/show ratings.

### Why Java?
Because my java was getting rusty and I wanted to brush it up a little bit. Maybe I'll rewrite it in another language later, we'll see.

## Screenshot?

![A screenshot of 'trakt-average' in action](https://i.imgur.com/9EXsTLk.png)

## Configuration

Create your own API app at <https://app.trakt.tv/settings/apps/api/new> (redirect URI `urn:ietf:wg:oauth:2.0:oob`, no extra permissions needed). New apps only get a **Client ID** and no Client Secret, which is all this tool needs: it signs in with the device-code flow against `auth.trakt.tv` (the Trakt library's own OAuth calls require a secret, so the app talks to the OAuth endpoints itself). The Client ID is public, but you still have to provide it, either as environment variable `TRAKT_CLIENT_ID` or in `~/.config/traktaverage/app.properties` (see `app.properties.example`). If your app was created earlier and has a secret, `CLIENT_SECRET` / `TRAKT_CLIENT_SECRET` is still honoured. Use `-Dapp.properties=<path>` or `TRAKT_CONFIG=<path>` for a different location.

On first run you'll be asked to authorize the app on trakt.tv; the tokens are stored (file mode `600`) in that file and refreshed automatically.

## How to use

### Download the jar

Every code change (`src/` or `pom.xml`) pushed to `master` that passes the tests is published automatically as a new [release](../../releases) (`v0.1.0`, `v0.1.1`, ...) with the runnable jar attached. Run it with `java -jar traktaverage-*.jar`. Pull requests are built and tested too, and their jar is available as the `traktaverage-jar` workflow artifact.

### Build and run

Requires JDK 11+ and Maven.

```
mvn package
java -jar target/traktaverage-0.0.1-SNAPSHOT.jar
```

Run with a custom config location:

```
java -Dapp.properties=/path/to/app.properties -jar target/traktaverage-0.0.1-SNAPSHOT.jar
```

### Options

| Option | Description |
| --- | --- |
| `--format table\|json` | Output format, default `table`. JSON is written to stdout only (prompts and warnings go to stderr), so it can be piped. |
| `--no-episodes` | Only list seasons and shows, not every rated episode (table output). |
| `--sync-seasons` | Preview setting each season's Trakt rating to its rounded average. Only seasons where every episode is rated are considered (specials are skipped); the preview goes to stderr. |
| `--apply` | With `--sync-seasons`: actually write the ratings to Trakt. |
| `--help` | Show usage. |

For every show the report lists, per season and for the whole show, the number of rated episodes out of all episodes (`6/18`), the calculated average (two decimals) and the rating currently on Trakt. The show average is taken over all rated episodes, not over the season averages.

### Run tests

```
mvn test
```

## Commit messages and changelog

Commits follow [Conventional Commits](https://www.conventionalcommits.org): `feat:`, `fix:`, `perf:`, `refactor:`, `test:`, `docs:`, `build:`/`deps:`, `ci:` or `chore:`, optionally with a scope (`fix(auth): ...`) and `!` for breaking changes (`feat!: ...`). The release workflow turns them into the release notes and into [`CHANGELOG.md`](CHANGELOG.md) using [git-cliff](https://git-cliff.org) (configured in `cliff.toml`). `CHANGELOG.md` is generated, don't edit it by hand. Commits without a prefix still show up, under "Other".
