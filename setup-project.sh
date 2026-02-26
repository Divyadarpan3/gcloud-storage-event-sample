#!/bin/bash
# Bootstrap a fresh project for this repo:
# - enable required APIs
# - ensure Eventarc service agent binding exists
# - grant GCS service agent Pub/Sub publisher (so GCS bucket events can flow to Eventarc)

set -euo pipefail

PROJECT_ID="${1:-$(gcloud config get-value project 2>/dev/null)}"
if [[ -z "${PROJECT_ID}" ]]; then
  echo "Usage: $0 <PROJECT_ID>"
  exit 1
fi

echo "Project: ${PROJECT_ID}"

echo "Enabling required APIs..."
gcloud services enable \
  cloudfunctions.googleapis.com \
  eventarc.googleapis.com \
  cloudbuild.googleapis.com \
  artifactregistry.googleapis.com \
  --project "${PROJECT_ID}"

PROJECT_NUMBER="$(gcloud projects describe "${PROJECT_ID}" --format='value(projectNumber)')"
echo "Project number: ${PROJECT_NUMBER}"

echo "Ensuring Eventarc service agent binding..."
gcloud projects add-iam-policy-binding "${PROJECT_ID}" \
  --member="serviceAccount:service-${PROJECT_NUMBER}@gcp-sa-eventarc.iam.gserviceaccount.com" \
  --role="roles/eventarc.serviceAgent"

echo "Granting GCS service agent Pub/Sub publisher..."
./setup-eventarc-gcs.sh "${PROJECT_ID}"

echo "Done. You can now run ./deploy.sh"
