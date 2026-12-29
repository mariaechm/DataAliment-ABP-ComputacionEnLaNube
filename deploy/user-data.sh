#!/bin/bash
# Script de inicio (User data) para Amazon Linux 2023 - APE 10
# Instala Docker, el plugin Compose, Git y el cliente MySQL
dnf update -y
dnf install -y docker git mariadb105
systemctl enable --now docker
usermod -aG docker ec2-user
mkdir -p /usr/local/lib/docker/cli-plugins
curl -SL https://github.com/docker/compose/releases/latest/download/docker-compose-linux-x86_64 \
  -o /usr/local/lib/docker/cli-plugins/docker-compose
chmod +x /usr/local/lib/docker/cli-plugins/docker-compose
