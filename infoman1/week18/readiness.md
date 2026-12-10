# Week 18 Release-Readiness Audit

This is the separate ongoing-assessment audit, not an exam answer or substitute for `test_matrix.md`.

## Repository/file manifest and source map

| Item | Location | Status |
|---|---|---|
| Final application branch | `finals` in `johnrusselgacayan-cell/webdev2` | Local branch created from `week17`; verify remote after push. |
| Application UI/API/auth | `src/main/resources/static/`, `src/main/java/com/acel/webdev2/` | Source included from cumulative Week 17. |
| MySQL schema/seed/report/privilege templates | `infoman1/week18/release/` | Present; installer and template need disposable-DB execution. |
| Setup, user and lecture guides | `infoman1/week18/setup.md`, `user_guide.md`, `lecture.md` | Present. |
| Test matrix and evidence | `infoman1/week18/test_matrix.md`, `evidence/` | Present; clearly identifies blocked/not-run checks. |
| Submission link and video index | `infoman1/week18/submission.md` | Source links present; video/timestamps pending recording. |

## Access and recording checks

| Check | Expected proof | Actual status |
|---|---|---|
| Repository permission | Anonymous/signed-out viewer can open `finals/infoman1/week18/` and source branch. | Push permission is confirmed and the authenticated GitHub listing contains the required paths. Anonymous branch-page and raw-file requests returned 404; public access is NOT VERIFIED. Confirm repository visibility or grant the assessor access before submission. |
| Required files accessible | Open submission, setup, lecture, test matrix, readiness, SQL release and evidence paths. | GitHub authenticated listing verified the branch files; anonymous access remains unverified because requests returned 404. |
| Unlisted video | Open the submitted YouTube link while signed out and verify video loads. | NOT READY: no video has been recorded/uploaded and no link exists. |
| Narration/audio | Listen to the full video while signed out; confirm intelligible narration and no secret exposure. | NOT READY: recording not produced. |
| Timestamp coverage | Each required walkthrough topic has a real timestamp in `submission.md`. | NOT READY: timestamp index must be filled from the final recording. |
| Test/source correspondence | Build/test the exact final branch before recording; make no source changes after recording without re-test/re-record. | Build evidence is recorded; final DB/browser cases remain outstanding. |

## Release status

The clean Maven build succeeds and the package artifact is recorded in [`evidence/release-build.md`](evidence/release-build.md). Database startup, SQL savepoint, account privilege probes, restore, browser UAT, video, and signed-out video checks remain blocked or pending. Anonymous repository access is also not verified. Do not mark the handoff ready until those are executed and this file is updated with actual results and links.
