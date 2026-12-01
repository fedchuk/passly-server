#!/usr/bin/env bash
set -euo pipefail

DEPLOY_USER="${DEPLOY_USER:-deploy}"

install -d -o "$DEPLOY_USER" -g "$DEPLOY_USER" /opt/passly /opt/edge /opt/edge/sites

docker network inspect edge >/dev/null 2>&1 || docker network create edge

if ! swapon --show=NAME --noheadings | grep -qx /swapfile; then
  [ -f /swapfile ] || fallocate -l 2G /swapfile
  chmod 600 /swapfile
  mkswap /swapfile >/dev/null
  swapon /swapfile
fi
grep -q '^/swapfile ' /etc/fstab || echo '/swapfile none swap sw 0 0' >> /etc/fstab

echo 'vm.swappiness=10' > /etc/sysctl.d/99-swappiness.conf
sysctl -q --system

swapon --show
docker network ls --filter name=^edge$
ls -ld /opt/passly /opt/edge/sites
