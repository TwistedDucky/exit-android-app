#!/usr/bin/env bash
set -e

# Block staging private IPv4 addresses (10.*, 192.168.*, 172.16-31.*) in committed files
IP_PATTERN='(10\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}|192\.168\.[0-9]{1,3}\.[0-9]{1,3}|172\.(1[6-9]|2[0-9]|3[0-1])\.[0-9]{1,3}\.[0-9]{1,3})'

echo "Checking for hardcoded private IP addresses..."
if git grep -E "$IP_PATTERN" -- ':!local.properties*' ':!docs/PLAN.md' ':!scripts/check-no-ips.sh'; then
    echo "ERROR: Hardcoded private IP address found in committed files!"
    exit 1
else
    echo "No hardcoded private IPs found."
fi
