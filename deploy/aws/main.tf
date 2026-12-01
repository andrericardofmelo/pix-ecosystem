terraform {
  required_version = ">= 1.5.0"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

provider "aws" {
  region = var.aws_region
}

variable "aws_region" {
  type    = string
  default = "sa-east-1"
}

variable "project" {
  type    = string
  default = "pix-ecosystem"
}

# VPC dedicada (conectividade futura RSFN via Direct Connect)
module "vpc" {
  source  = "terraform-aws-modules/vpc/aws"
  version = "~> 5.0"

  name = "${var.project}-vpc"
  cidr = "10.20.0.0/16"

  azs             = ["${var.aws_region}a", "${var.aws_region}b"]
  private_subnets = ["10.20.1.0/24", "10.20.2.0/24"]
  public_subnets  = ["10.20.101.0/24", "10.20.102.0/24"]
}

# EKS - APIs Spring
# module "eks" { ... }

# MSK - Kafka
# resource "aws_msk_cluster" "pix" { ... }

# DocumentDB / MongoDB Atlas endpoint via PrivateLink
# resource "aws_docdb_cluster" "pix" { ... }

# Secrets Manager - certificados ICP-Brasil
resource "aws_secretsmanager_secret" "icp_keystore" {
  name = "${var.project}/icp-keystore"
}

# API Gateway + WAF na borda
# resource "aws_apigatewayv2_api" "pix" { ... }

# CloudWatch + AMP para metricas Micrometer (OTel Collector sidecar no EKS)
output "vpc_id" {
  value = module.vpc.vpc_id
}