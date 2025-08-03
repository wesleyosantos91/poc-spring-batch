#!/bin/bash

# Configuration Environment Variables
AWS_REGION="us-east-1"
AWS_PROFILE="localstack-profile"
AWS_ENDPOINT_URL=http://localhost:4566
QUEUE_NAME="event-publisher-queue"
QUEUE_DLQ_NAME="event-publisher-queue-dlq"

echo "########### Creating SQS ###########"

aws sqs create-queue --endpoint-url $AWS_ENDPOINT_URL --queue-name $QUEUE_NAME --profile $PROFILE --region $AWS_REGION
aws sqs create-queue --endpoint-url $AWS_ENDPOINT_URL --queue-name $QUEUE_DLQ_NAME --profile $PROFILE --region $AWS_REGION
echo "########### Listing SQS ###########"

aws sqs list-queues --endpoint-url $AWS_ENDPOINT_URL --profile $PROFILE --region $AWS_REGION