gcloud functions deploy java-gcs-handler \
    --project=divyafirstappp \
    --gen2 \
    --runtime=java21 \
    --entry-point=com.example.GcsTriggerFunction \
    --region=us-central1 \
    --trigger-event-filters="type=google.cloud.storage.object.v1.finalized" \
    --trigger-event-filters="bucket=divya-gcloud-test-2" \
    --source=.