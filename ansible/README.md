# Infrastructure as Code - Ansible

## Author
Ali Touaiti - 4FINTECH3 - ESPRIT

## Objective
Automate the configuration, startup, shutdown and health
verification of the DevOps infrastructure using Ansible.

## Managed infrastructure
- Docker
- Jenkins
- SonarQube and PostgreSQL
- Spring Boot
- Angular
- MySQL
- Prometheus
- Grafana
- Minikube and Kubernetes

## Requirements
- Ansible Core 2.16+
- Existing Docker containers
- Docker and Jenkins installed
- Minikube profile: esprit-devops
- Kubernetes namespace: esprit
- Local Kubernetes authentication

## Playbooks

### Startup and configuration

ansible-playbook -i ansible/inventory.ini ansible/startup.yml --ask-become-pass

Enables system services, configures Docker restart policies,
starts existing containers and restores Minikube.

### Health verification

ansible-playbook -i ansible/inventory.ini ansible/healthcheck.yml

Verifies HTTP endpoints, database readiness,
Kubernetes deployments and application availability.

### Graceful shutdown

ansible-playbook -i ansible/inventory.ini ansible/shutdown.yml --ask-become-pass

Stops project services without deleting containers,
persistent volumes or databases.

Stop ngrok manually and ensure no Jenkins builds are running
before executing the shutdown playbook.

## Test results

| Test | OK | Changed | Failed |
|------|----|---------|--------|
| Initial configuration | 10 | 1 | 0 |
| Idempotency | 9 | 0 | 0 |
| Shutdown | 6 | 3 | 0 |
| Recovery | 11 | 2 | 0 |
| Final health check | 8 | 0 | 0 |

## Idempotency
Repeated execution of the startup playbook produces
changed=0 when the infrastructure is already configured.

## Benefits
- Automated infrastructure management
- Repeatable configuration
- Reduced manual intervention
- Service health verification
- Graceful shutdown and recovery
- Preservation of persistent data

## Limitations
The playbooks manage existing infrastructure.
They do not provision a completely new machine.
Ngrok is managed separately.
A full laptop reboot test has not yet been performed.
