# GCS Bucket Watcher

Java function triggered on GCS object finalize; parses file metadata and POSTs it to an external endpoint.

---

## Prerequisites

- **gcloud** installed and authenticated (`gcloud auth login`, `gcloud config set project <PROJECT_ID>`).
- **Java 17**.
- **Gradle** (or use `./gradlew`).
- **Billing** enabled on the project.
- **APIs** enabled:

```bash
gcloud services enable cloudfunctions.googleapis.com eventarc.googleapis.com cloudbuild.googleapis.com artifactregistry.googleapis.com
```

- **IAM**: Identity deploying needs `roles/cloudfunctions.developer`. See [Gen2 setup](https://cloud.google.com/functions/docs/2nd-gen/setup) for service account roles.

- **One-time: Eventarc + GCS** — So Eventarc can receive bucket events, the GCS service account must be allowed to publish to Pub/Sub (Eventarc uses it under the hood). Run once per project:

```bash
./setup-eventarc-gcs.sh
```

Or manually (replace `PROJECT_ID` and `PROJECT_NUMBER`):

```bash
gcloud projects add-iam-policy-binding PROJECT_ID \
  --member="serviceAccount:service-PROJECT_NUMBER@gs-project-accounts.iam.gserviceaccount.com" \
  --role="roles/pubsub.publisher"
```

Get `PROJECT_NUMBER` with: `gcloud projects describe PROJECT_ID --format='value(projectNumber)'`.

---

## Run

```bash
./deploy.sh
```

Set the bucket in `deploy.sh` via `--trigger-event-filters="bucket=YOUR_BUCKET"`. Upload a file to that bucket to invoke the function.

---

## Project layout

| Path | Purpose |
|------|--------|
| `src/main/java/com/example/GcsTriggerFunction.java` | Function entrypoint; parses event, POSTs to httpbin |
| `deploy.sh` | Deploy command (Gen2 + Eventarc) |
| `setup-eventarc-gcs.sh` | One-time: grant GCS → Eventarc (Pub/Sub publisher) |
| `build.gradle` | Dependencies and `runFunction` for local run |

Local run: `./gradlew runFunction`, then POST a CloudEvent to `http://localhost:8080/` (e.g. `Content-Type: application/cloudevents+json` with GCS-style event payload).
