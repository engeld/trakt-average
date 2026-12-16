# Changelog

All notable changes to this project are documented here. The file is generated
from the commit history by the release workflow, do not edit it by hand.

## v0.0.7 - 2026-12-16

### Features
- Add --show to filter by show title ([40cd364](https://github.com/engeld/trakt-average/commit/40cd3641662cb1e7225f412defca81bf506b0014))
- Add --min-complete to sync partly rated seasons and shows ([4dcd21e](https://github.com/engeld/trakt-average/commit/4dcd21edb81fe1159e8b6b5636b766a0c6504c5a))
- Add --check to verify the configuration and login ([743a43a](https://github.com/engeld/trakt-average/commit/743a43afe1662c6004ca33c7a98a55edaac43a59))


### Bug fixes
- Only update the progress line in place on a terminal ([4d41d75](https://github.com/engeld/trakt-average/commit/4d41d754a0affe80003732c3a3fbe31df849a6db))


### Build and dependencies
- Add Homebrew formula updated by the release workflow ([6426621](https://github.com/engeld/trakt-average/commit/6426621813c1b2b7a3b0241a2d38e16254c60674))


### CI
- Test version script, lint workflows and preview the changelog on PRs ([c6c3016](https://github.com/engeld/trakt-average/commit/c6c3016e7a89bc5e2c9910362d39ac7d54fd6a1d))
- Add Dependabot version updates for Maven and GitHub Actions ([83cc2da](https://github.com/engeld/trakt-average/commit/83cc2dadbe20d27ccc349dfe6e8debfb8b7685cc))


## v0.0.6 - 2026-12-16

### Features
- Paginate ratings, retry on rate limits and add --sync-shows ([b411b4f](https://github.com/engeld/trakt-average/commit/b411b4fc11c1ce7540f50e36b3e06d783febad3c))


### Documentation
- Update screenshot ([cb6ffdb](https://github.com/engeld/trakt-average/commit/cb6ffdbde1a56a2de499f02877825e816b03b4d1))
- Restructure README ([acb86e1](https://github.com/engeld/trakt-average/commit/acb86e116789446e88e170a13ec80c6da1da615c))


## v0.0.5 - 2026-12-16

### Features
- Sync fully rated season ratings to Trakt with --sync-seasons [--apply] ([daab795](https://github.com/engeld/trakt-average/commit/daab7959a1820209fd58b8c45e40375c43ff1756))


## v0.0.4 - 2026-12-16

### CI
- Generate changelog and release notes with git-cliff ([8eb98ca](https://github.com/engeld/trakt-average/commit/8eb98ca42d13c9594aab2d953c6a35fd2f8e5ae3))


## v0.0.3 - 2026-12-16

### Other
- List episodes by default and show rated/total episode counts ([a9f894c](https://github.com/engeld/trakt-average/commit/a9f894c44eb7b68a0aee53c85860bd3ffc12655e))


## v0.0.2 - 2026-12-16

### Other
- Only release on code changes ([ed053c1](https://github.com/engeld/trakt-average/commit/ed053c1193efefab19e3c95d28ae020340a152e8))
- Split App into options, client, summaries and formatters; add table and JSON output ([fa744de](https://github.com/engeld/trakt-average/commit/fa744deaf2438451e34dd6faebad94f816b6a3d1))


## v0.0.1 - 2026-12-16

### Bug fixes
- Fix link to trakt ([0a9f96e](https://github.com/engeld/trakt-average/commit/0a9f96e869a95e075ff11dbbcad19766d821fbce))
- Fix formating ([7eb90c6](https://github.com/engeld/trakt-average/commit/7eb90c6a845f1f62c14f1c5b0f4d286a2869e90c))


### Other
- Initial Import - Calculate show/season-average from rated episodes ([7fda71a](https://github.com/engeld/trakt-average/commit/7fda71aad52e2b45de80347ce49300b2b5417dbb))
- Initial commit ([5ca0c91](https://github.com/engeld/trakt-average/commit/5ca0c9191fc6df9ce53e357f8058b77f1710c408))
- Update README.md ([ba76134](https://github.com/engeld/trakt-average/commit/ba761348872d22bf073cb581f398aff2d901afb4))
- Ok, now link should be fixed ([07ce4d8](https://github.com/engeld/trakt-average/commit/07ce4d8c052248e51c250040bf5806e6aa932205))
- Merge branch 'master' of github.com:engeld/trakt-average ([c777922](https://github.com/engeld/trakt-average/commit/c777922edd304923be58450f828bb9da6254e504))
- Removed API which unfortunately was checked-in by accident ([7add81d](https://github.com/engeld/trakt-average/commit/7add81d09ea832bb599d3656c8e6dc0a259d8d9f))
- Add property-handling and skeleton-property file ([2b25ab5](https://github.com/engeld/trakt-average/commit/2b25ab5927a760ddc686a84842f4200746cee83c))
- Code cleanup + new functionality: fetch rating of shows/seasons ([27d70a5](https://github.com/engeld/trakt-average/commit/27d70a5022b3ade380018fc7357ef630e0f0ebb1))
- Finished display of comparison result of all the ratings ([3b48825](https://github.com/engeld/trakt-average/commit/3b48825fd13e6f28110b2f63f513dd4d23502491))
- Correct a statement I made. ([e8acff4](https://github.com/engeld/trakt-average/commit/e8acff43f35701504a420f7a90123db45eb640da))
- Add a screenshot ([3ac6fcc](https://github.com/engeld/trakt-average/commit/3ac6fcc7beaed3fb17c6c1f75377410f81a218af))
- Bump junit from 4.11 to 4.13.1 ([daef905](https://github.com/engeld/trakt-average/commit/daef9055d53d32b7e622762ebc15c656e65bf6fe))
- Merge pull request #1 from engeld/dependabot/maven/junit-junit-4.13.1 ([c0f7e14](https://github.com/engeld/trakt-average/commit/c0f7e14feeee8d556ddc8e275c2c5e1508e0fbce))
- Create maven.yml ([6e3567d](https://github.com/engeld/trakt-average/commit/6e3567d1a615a97c403bf314f7bb1cc55f8f4971))
- Bump log4j-core from 2.13.3 to 2.17.0 ([4af94ee](https://github.com/engeld/trakt-average/commit/4af94ee9bbc3f3a4524f9dd1ce05a8bd914264f6))
- Merge pull request #7 from engeld/dependabot/maven/org.apache.logging.log4j-log4j-core-2.17.0 ([f229b8b](https://github.com/engeld/trakt-average/commit/f229b8b70e706d40eb4a2449864e565ce2ac0086))
- Bump log4j-api from 2.13.3 to 2.17.0 ([039eaf7](https://github.com/engeld/trakt-average/commit/039eaf76f67cc97c246ff4d028fe778354cf3f96))
- Merge pull request #6 from engeld/dependabot/maven/org.apache.logging.log4j-log4j-api-2.17.0 ([7b58d06](https://github.com/engeld/trakt-average/commit/7b58d066a79282c89d65201142af4134fc81d47f))
- Move secrets out of repo, harden auth, fix episode labels and nulls, add tests ([039bd33](https://github.com/engeld/trakt-average/commit/039bd3341807de72b2b89ceebb7390566c10a125))
- Support Trakt apps without client secret via secret-free device flow ([1548815](https://github.com/engeld/trakt-average/commit/154881597d2beeabef60457ea1ba8c9575068046))
- Key ratings by Trakt show id and keep every rated season ([ac7456f](https://github.com/engeld/trakt-average/commit/ac7456f2d285c300e21ca6916bd01cc4f7322d41))
- Build runnable fat jar, fix log4j alerts, update dependencies ([6307cc7](https://github.com/engeld/trakt-average/commit/6307cc7499050ee014b31b16851e36ef21d1fe67))
- Update actions, upload jar artifact, publish releases on tags ([ee314b0](https://github.com/engeld/trakt-average/commit/ee314b040f092107233ccaa8b7de74302818152f))
- Publish a release with the jar on every push to master ([2d23c6d](https://github.com/engeld/trakt-average/commit/2d23c6d56778266e95ebae880509e134515fde4b))


