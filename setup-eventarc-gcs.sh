#!/bin/bash
# One-time: grant GCS service account permission to publish events to Pub/Sub
# so Eventarc can receive bucket (e.g. object finalize) events.

set -e
PROJECT_ID="${1:-$(gcloud config get-value project)}"
PROJECT_NUMBER=$(gcloud projects describe "$PROJECT_ID" --format='value(projectNumber)')
GCS_SA="service-${PROJECT_NUMBER}@gs-project-accounts.iam.gserviceaccount.com"

echo "Project: $PROJECT_ID (number: $PROJECT_NUMBER)"
echo "Granting roles/pubsub.publisher to $GCS_SA"
gcloud projects add-iam-policy-binding "$PROJECT_ID" \
  --member="serviceAccount:${GCS_SA}" \
  --role="roles/pubsub.publisher" \
echo "Done. Eventarc can now receive GCS bucket events."