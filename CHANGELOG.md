# Changelog

All notable changes to this project are documented here. The file is generated
from the commit history by the release workflow, do not edit it by hand.

## v0.0.6 - 2026-12-16

### Features
- Paginate ratings, retry on rate limits and add --sync-shows ([772c5b9](https://github.com/engeld/trakt-average/commit/772c5b979edbc0b7c751d0509f4ad48c6b438692))


### Documentation
- Update screenshot ([021fea2](https://github.com/engeld/trakt-average/commit/021fea228480e460c520d703401ea41fac1295c5))
- Restructure README ([d455dc4](https://github.com/engeld/trakt-average/commit/d455dc48428b41dcc69bc290056672f40bb8d50d))


## v0.0.5 - 2026-12-16

### Features
- Sync fully rated season ratings to Trakt with --sync-seasons [--apply] ([e3b8d62](https://github.com/engeld/trakt-average/commit/e3b8d62260836e844d32bab140593f53eae2fe80))


## v0.0.4 - 2026-12-16

### CI
- Generate changelog and release notes with git-cliff ([f3c730c](https://github.com/engeld/trakt-average/commit/f3c730c322dbfda904d538d908aa81eb83ef6e3c))


## v0.0.3 - 2026-12-16

### Other
- List episodes by default and show rated/total episode counts ([65b1fd9](https://github.com/engeld/trakt-average/commit/65b1fd9996bdf4cc5e4ad6e6df8785ea69d58940))


## v0.0.2 - 2026-12-16

### Other
- Only release on code changes ([71495f5](https://github.com/engeld/trakt-average/commit/71495f5a3db58fa7651c6d161dd6e41028ae92a0))
- Split App into options, client, summaries and formatters; add table and JSON output ([a90aa29](https://github.com/engeld/trakt-average/commit/a90aa29e588fc6c745bc34a63328363ba379f76b))


## v0.0.1 - 2026-12-16

### Bug fixes
- Fix link to trakt ([8203ed3](https://github.com/engeld/trakt-average/commit/8203ed370136cbc4ff3fad03e659b18079f2acb9))
- Fix formating ([d88f0de](https://github.com/engeld/trakt-average/commit/d88f0de81fb853c2b58161f105cd027e1121868c))


### Other
- Initial Import - Calculate show/season-average from rated episodes ([3571bce](https://github.com/engeld/trakt-average/commit/3571bce3002b337dec4055559373f3f37e200836))
- Initial commit ([34d2110](https://github.com/engeld/trakt-average/commit/34d2110596337b9157a3c22bbbb9b45d5825a97a))
- Update README.md ([5a0cddf](https://github.com/engeld/trakt-average/commit/5a0cddfcb55e295e9349873fbcb2630caa9a81d5))
- Ok, now link should be fixed ([296f7b1](https://github.com/engeld/trakt-average/commit/296f7b10ecb49d5edd2023fbf81970d64f09d817))
- Merge branch 'master' of github.com:engeld/trakt-average ([d4d336c](https://github.com/engeld/trakt-average/commit/d4d336c3c39715f7b019c04de28738525c3452a0))
- Removed API which unfortunately was checked-in by accident ([694f962](https://github.com/engeld/trakt-average/commit/694f962d5da2e418e298aec7ccc8d987f3e7edfb))
- Add property-handling and skeleton-property file ([f11dbd7](https://github.com/engeld/trakt-average/commit/f11dbd74bc97629648e7bf8ceebe7567c967d7ab))
- Code cleanup + new functionality: fetch rating of shows/seasons ([6ac7629](https://github.com/engeld/trakt-average/commit/6ac7629282468087adf48564d1a1358880e9e1d6))
- Finished display of comparison result of all the ratings ([5079307](https://github.com/engeld/trakt-average/commit/5079307fec64e61894ac92aecda475805123e6ae))
- Correct a statement I made. ([a25b946](https://github.com/engeld/trakt-average/commit/a25b946eef8f69b383035245b86544f22bcda612))
- Add a screenshot ([46009ad](https://github.com/engeld/trakt-average/commit/46009adbc7576c13ff8e04b1d374372c72620f49))
- Bump junit from 4.11 to 4.13.1 ([ba7b69e](https://github.com/engeld/trakt-average/commit/ba7b69e3c9e9e5cc53ddb1ab6639bd2b1fd24cdf))
- Merge pull request #1 from engeld/dependabot/maven/junit-junit-4.13.1 ([260cdb5](https://github.com/engeld/trakt-average/commit/260cdb5937301f48d3db3a09ffc78506bf5b8ab7))
- Create maven.yml ([32f07cb](https://github.com/engeld/trakt-average/commit/32f07cb452a5fe3a8127fd7ceb09d6344245af9d))
- Bump log4j-core from 2.13.3 to 2.17.0 ([dea0b22](https://github.com/engeld/trakt-average/commit/dea0b22d92db4a9ad6b033886d2b834f0134e04b))
- Merge pull request #7 from engeld/dependabot/maven/org.apache.logging.log4j-log4j-core-2.17.0 ([a307fff](https://github.com/engeld/trakt-average/commit/a307fffcd70f2810bc6f1f08625a7f5c08756546))
- Bump log4j-api from 2.13.3 to 2.17.0 ([79bb390](https://github.com/engeld/trakt-average/commit/79bb390ad75bc1b031e5ee1f3d9c32109bd2579f))
- Merge pull request #6 from engeld/dependabot/maven/org.apache.logging.log4j-log4j-api-2.17.0 ([d1cea11](https://github.com/engeld/trakt-average/commit/d1cea1149bef8381804644f1a7e218663b8f264c))
- Move secrets out of repo, harden auth, fix episode labels and nulls, add tests ([25ec7dc](https://github.com/engeld/trakt-average/commit/25ec7dc85418285b87314f741bbcd98c6b1e65b7))
- Support Trakt apps without client secret via secret-free device flow ([53ad0e3](https://github.com/engeld/trakt-average/commit/53ad0e36c5f36c6bb6f58b5b8625300130c631a6))
- Key ratings by Trakt show id and keep every rated season ([0e0b514](https://github.com/engeld/trakt-average/commit/0e0b51484631b0eaef18e38a237dc9dc1cd24469))
- Build runnable fat jar, fix log4j alerts, update dependencies ([ef21332](https://github.com/engeld/trakt-average/commit/ef21332c9021dd1d8f83b5e42bc22d6ea30adf69))
- Update actions, upload jar artifact, publish releases on tags ([14821c9](https://github.com/engeld/trakt-average/commit/14821c9bf2b77c4f4e512fbdfbbe585f66bafc44))
- Publish a release with the jar on every push to master ([972f8ee](https://github.com/engeld/trakt-average/commit/972f8eefa7af4c195ce26b6c6b7266554a08d18c))


