# Push to GitHub and connect AWS (ECR + ECS)

This project includes [`.github/workflows/aws-ecs.yml`](../.github/workflows/aws-ecs.yml), which runs tests on every push/PR and, on pushes to `main`, builds a Docker image, pushes it to **Amazon ECR**, and triggers an **ECS** rolling deployment.

## 1. Create the GitHub repository

1. On GitHub: **New repository** (empty, no README if you already have code locally).
2. In your project folder:

```bash
cd /path/to/springbootdeploy
git init
git add .
git commit -m "Initial commit: Spring Boot + Docker + AWS workflow"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git
git push -u origin main
```

Replace `YOUR_USERNAME` / `YOUR_REPO` with your account and repository name.

## 2. One-time AWS setup (console or CLI)

You need:

| AWS resource | Purpose |
|--------------|---------|
| **ECR** repository | Stores the Docker image (e.g. `springbootdeploy`). |
| **ECS** cluster + **Fargate** service | Runs your container behind an ALB (or public IP) as you configured. |
| **Task definition** | Container image must point at your ECR URI (e.g. `.../springbootdeploy:latest` or a tag your pipeline pushes). |
| **IAM OIDC identity provider** for `token.actions.githubusercontent.com` | Lets GitHub Actions assume a role without long-lived keys. |
| **IAM role** for GitHub Actions | Trust policy limited to your repo; permissions to push to ECR and call `ecs:UpdateService`. |

Official references:

- [Configuring OpenID Connect in Amazon Web Services](https://docs.github.com/en/actions/deployment/security-hardening-your-deployments/configuring-openid-connect-in-amazon-web-services)
- [aws-actions/configure-aws-credentials](https://github.com/aws-actions/configure-aws-credentials)

### IAM role trust policy (example)

Restrict `sub` to your repository so only that repo can assume the role:

```json
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": {
        "Federated": "arn:aws:iam::YOUR_ACCOUNT_ID:oidc-provider/token.actions.githubusercontent.com"
      },
      "Action": "sts:AssumeRoleWithWebIdentity",
      "Condition": {
        "StringEquals": {
          "token.actions.githubusercontent.com:aud": "sts.amazonaws.com"
        },
        "StringLike": {
          "token.actions.githubusercontent.com:sub": "repo:YOUR_GITHUB_USER/YOUR_REPO:*"
        }
      }
    }
  ]
}
```

Attach policies (or a custom policy) that allow at least:

- ECR: `GetAuthorizationToken`, `BatchCheckLayerAvailability`, `PutImage`, `InitiateLayerUpload`, `UploadLayerPart`, `CompleteLayerUpload`, `BatchGetImage`
- ECS: `UpdateService`, `DescribeServices`, `DescribeTaskDefinition`, `RegisterTaskDefinition` (if you later automate task defs)
- PassRole on the **task execution role** if you register task definitions from the pipeline (optional for the minimal workflow)

## 3. GitHub configuration

### Secret (required for deploy)

| Name | Value |
|------|--------|
| `AWS_ROLE_ARN` | ARN of the IAM role GitHub will assume (e.g. `arn:aws:iam::123456789012:role/github-actions-springbootdeploy`). |

**Settings → Secrets and variables → Actions → New repository secret.**

### Variables (required for deploy)

**Settings → Secrets and variables → Actions → Variables** (tab **Variables**):

| Name | Example | Purpose |
|------|---------|---------|
| `AWS_REGION` | `us-east-1` | Region for ECR and ECS. |
| `ECR_REPOSITORY` | `springbootdeploy` | ECR repository name (not full URL). |
| `ECS_CLUSTER` | `my-cluster` | ECS cluster name. |
| `ECS_SERVICE` | `springbootdeploy-svc` | ECS service name to redeploy. |

### Optional: GitHub Environment

You can wrap the deploy job in `environment: production` in the workflow file if you want [deployment protection rules](https://docs.github.com/en/actions/deployment/targeting-different-environments/using-environments-for-deployment) (approvals, wait timers). The default workflow does not require it.

## 4. How the deploy job behaves

1. On **push to `main`**, after tests pass, the job assumes `AWS_ROLE_ARN` via OIDC.
2. Logs in to ECR and pushes:

   - `registry/repo:${{ github.sha }}`
   - `registry/repo:latest`

3. Runs `aws ecs update-service --force-new-deployment` so ECS starts new tasks (rolling deployment) using the task definition already associated with the service.

**Important:** Your ECS task definition must reference an image tag your workflow updates—typically **`latest`** or the same SHA if you register task definitions per deploy. If the service still points at an old image URI/tag, add a step to register a new task definition revision or align tags in ECR and the task definition.

## 5. Verify

- **GitHub:** Actions tab → latest workflow run (green check on test + deploy).
- **AWS:** ECS → service → **Deployments** tab; **CloudWatch Logs** for the task log group you configured in the task definition.
- **App:** ALB DNS name or public IP → `GET /api/hello`, `GET /actuator/health`.

## 6. Cost note

Running Fargate, ALB, and NAT (if private subnets) incurs charges. Use billing alarms and delete test resources when finished learning.
