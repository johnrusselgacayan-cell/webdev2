# INFOMAN1 Week 18 Submission

## Submission references

- Repository: `https://github.com/johnrusselgacayan-cell/webdev2`
- Final application branch: `finals`
- Final application source: `https://github.com/johnrusselgacayan-cell/webdev2/tree/finals`
- INFOMAN1 final folder: `https://github.com/johnrusselgacayan-cell/webdev2/tree/finals/infoman1/week18`
- Repository permission check: GitHub page/raw-file requests without authentication returned 404; confirm public visibility or grant the assessor access before submitting.
- Final commit: use the latest commit shown on the `finals` branch when submitting; include the full SHA if a fixed commit reference is required.
- Student: enter the assessed student's name.
- Contributors: state the actual authorized group/contributor list; do not assume contributors.

## Recorded defense

- Unlisted YouTube URL: **NOT RECORDED / NOT UPLOADED**.
- Signed-out playback and audio check: **NOT DONE**.
- Timestamp index: add actual timestamps after the final recording and playback check. Planned chapters:
  - `__:__` Identity, branch, project problem and requirements
  - `__:__` ERD, keys, dependencies and normalization
  - `__:__` Packaged app CRUD, validation and delete policy
  - `__:__` Report view definition, result and base-data change
  - `__:__` Atomic app transaction, failure rollback and SQL savepoint
  - `__:__` Runtime/report accounts, denied operations and revoke/restore
  - `__:__` Tests, defect diagnosis, restore target and persistence
  - `__:__` Individual technical explanation and known limitations

The source branch and release package are prepared, but the submission is not final until the student records/uploads the defense and replaces these explicit pending fields with the real link and timestamps. Do not invent a URL or timestamps.

## Release status and limitations

The final branch includes the cumulative Spring Boot/vanilla-JS/MySQL source, Week 17 setup/run documentation, a clean SQL release package, schema/view/privilege templates, savepoint and restore procedures, and a final test/evidence matrix.

The packaged build succeeds, but four DB-dependent Maven tests were skipped in the current environment. No final MySQL installation, SQL savepoint, access-control revoke/restore, separate-target restore, packaged startup, or final browser UAT has been executed in this session because the required database/app environment variables are absent. Prior Week 16 SQL results are referenced as historical course evidence only, not as final-branch execution.

See [`readiness.md`](readiness.md) for the separate release-readiness audit and [`test_matrix.md`](test_matrix.md) for actual versus pending evidence.
