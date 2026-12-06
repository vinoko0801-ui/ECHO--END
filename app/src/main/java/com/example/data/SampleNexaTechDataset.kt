package com.example.data

import com.example.model.EmployeeStatus
import com.example.model.MemoryCategory
import com.example.model.RadarSeverity

data class SeedMemoryItem(
    val docId: String,
    val title: String,
    val category: MemoryCategory,
    val sourceFileName: String,
    val pageRef: String,
    val summary: String,
    val content: String,
    val pastMistakes: List<String>,
    val linkedDocIds: List<String>,
    val linkedDocTitles: List<String>,
    val teamName: String,
    val sharedCrossTeam: Boolean
)

data class SeedEmployeeItem(
    val docId: String,
    val email: String,
    val fullName: String,
    val teamName: String,
    val roleTitle: String,
    val passkey: String,
    val status: EmployeeStatus
)

data class SeedTeamRadarItem(
    val docId: String,
    val teamName: String,
    val conversationSummary: String,
    val sharedProblemTitle: String,
    val severity: RadarSeverity,
    val affectedTeams: List<String>,
    val recommendedFix: String,
    val progressPercent: Int = 72
)

object SampleEnterpriseDataset {
    val memoryDocuments: List<SeedMemoryItem> = listOf(
        SeedMemoryItem(
            docId = "nexa_postmortem_q2_redis",
            title = "Q2 Redis Cache Stampede Post-Mortem",
            category = MemoryCategory.SOLVED_PROBLEM,
            sourceFileName = "PostMortem_Q2_Redis.pdf",
            pageRef = "p.3",
            summary = "Resolved 14-minute API outage caused by synchronized 60s Redis TTL expiry. Implemented +/-20% jittered TTLs and Go singleflight request coalescing.",
            content = """
                INCIDENT ID: INC-2026-0412 (Enterprise Platform Engineering)
                Root Cause: All edge session & catalog keys expired simultaneously every 60 seconds, flooding PostgreSQL read replicas with 48k QPS.
                Resolution: Added random +/-20% TTL jitter, singleflight deduplication on cache miss, and stale-while-revalidate fallback headers.
                Latency dropped from 4,200ms P99 back to 38ms within 4 minutes of rollout.
                Warning: Never store unencrypted raw JWT payloads or customer PAN fields in shared Redis clusters (see Security_Data_Retention_Policy.pdf Sec 4.2).
            """.trimIndent(),
            pastMistakes = listOf(
                "Used fixed 60s TTL without jitter across 120k hot keys",
                "Disabled circuit breaker fallback to stale cache during replica saturation"
            ),
            linkedDocIds = listOf("nexa_gmail_gateway_timeout", "nexa_policy_data_retention"),
            linkedDocTitles = listOf("API_Gateway_Timeout.eml", "Security_Data_Retention_Policy.pdf"),
            teamName = "Platform Engineering",
            sharedCrossTeam = true
        ),
        SeedMemoryItem(
            docId = "nexa_gmail_gateway_timeout",
            title = "Re: API Gateway Timeout Cascade & Replica Lock",
            category = MemoryCategory.DISCUSSION,
            sourceFileName = "API_Gateway_Timeout.eml",
            pageRef = "Thread #408",
            summary = "VP Infra Elena Rostova & Marcus Vance trace Tuesday's 504 timeouts to un-jittered Redis cache expiry and missing upstream circuit breakers.",
            content = """
                From: elena.rostova@enterprise.com
                To: platform-eng@enterprise.com, payments-core@enterprise.com
                Subject: Re: API Gateway Timeout Cascade & Replica Lock
                
                Team — Confirmed that Payments Core and Edge Gateway hit the exact same bottleneck yesterday.
                When Redis keys evicted together, both services retried simultaneously without exponential backoff.
                Please cross-reference PostMortem_Q2_Redis.pdf (p.3) and Payments_Retry_Incident.md before shipping Q3 Aurora Gateway.
            """.trimIndent(),
            pastMistakes = listOf(
                "Aggressive 100ms retry loop amplified traffic 6x during brownout"
            ),
            linkedDocIds = listOf("nexa_postmortem_q2_redis", "nexa_payments_retry_incident"),
            linkedDocTitles = listOf("PostMortem_Q2_Redis.pdf", "Payments_Retry_Incident.md"),
            teamName = "Infrastructure",
            sharedCrossTeam = true
        ),
        SeedMemoryItem(
            docId = "nexa_payments_retry_incident",
            title = "Payments Webhook Retry Storm & Idempotency",
            category = MemoryCategory.BUG,
            sourceFileName = "Payments_Retry_Incident.md",
            pageRef = "Sec 2.1",
            summary = "Unbounded webhook retries caused duplicate invoice charges across Payments Core and Billing Ledger during gateway brownouts.",
            content = """
                Teams Affected: Payments Core, Billing Ledger, Checkout API.
                Issue: Downstream webhook consumers lacked deterministic idempotency keys and retried immediately on HTTP 502/504.
                Fix Applied: Mandatory X-Idempotency-Key header persisted in Redis for 24h (hashed token only, no PII) + jittered exponential backoff (1s, 4s, 16s).
            """.trimIndent(),
            pastMistakes = listOf(
                "Missing idempotency key on asynchronous billing webhooks",
                "Zero dead-letter queue isolation for poisoned payment events"
            ),
            linkedDocIds = listOf("nexa_gmail_gateway_timeout", "nexa_project_aurora_gateway"),
            linkedDocTitles = listOf("API_Gateway_Timeout.eml", "Project_Aurora_Gateway.pdf"),
            teamName = "Payments Core",
            sharedCrossTeam = true
        ),
        SeedMemoryItem(
            docId = "nexa_project_aurora_gateway",
            title = "Project Aurora: Q3 Edge Gateway & Cache Mesh",
            category = MemoryCategory.PROJECT,
            sourceFileName = "Project_Aurora_Gateway.pdf",
            pageRef = "p.1-12",
            summary = "Architecture RFC for Enterprise unified Q3 API Gateway featuring adaptive rate limiting, singleflight caching, and regional failover.",
            content = """
                Project Aurora proposes migrating 14 legacy microservices behind an Envoy-based Edge Gateway with distributed Redis L2 caching.
                Key Requirements: P99 < 50ms, zero duplicate payment webhooks, strict compliance with Enterprise Security Policy Sec 4.2.
                Open Question: Should edge cache store raw session JWTs for faster local validation? (Check Policy conflict before finalizing!)
            """.trimIndent(),
            pastMistakes = listOf(
                "Previous Q1 gateway prototype lacked per-tenant rate limit quotas"
            ),
            linkedDocIds = listOf("nexa_postmortem_q2_redis", "nexa_policy_data_retention"),
            linkedDocTitles = listOf("PostMortem_Q2_Redis.pdf", "Security_Data_Retention_Policy.pdf"),
            teamName = "Platform Engineering",
            sharedCrossTeam = false
        ),
        SeedMemoryItem(
            docId = "nexa_policy_data_retention",
            title = "Security & Data Retention Policy (2026 Rev 4)",
            category = MemoryCategory.POLICY,
            sourceFileName = "Security_Data_Retention_Policy.pdf",
            pageRef = "Sec 4.2",
            summary = "Mandatory compliance rule prohibiting unencrypted JWTs, raw PII, emails, or payment PANs inside Redis caches or telemetry logs.",
            content = """
                POLICY MANDATE 4.2 (STRICT ENFORCEMENT):
                1. Never store raw unencrypted JWT tokens, OAuth refresh tokens, or customer PII (emails, SSNs, PANs) in Redis, Memcached, or analytics logs.
                2. Cache keys and session tokens stored in L2 cache MUST be SHA-256 hashed or AES-GCM encrypted with 24-hour hard TTL ceilings.
                3. Any service proposing unencrypted token caching or >30 day log retention violates SOC2 Type II controls and MUST be flagged as a Policy Conflict.
            """.trimIndent(),
            pastMistakes = listOf(
                "2025 staging leak exposed raw JWT claims in plaintext debug Redis logs"
            ),
            linkedDocIds = listOf("nexa_postmortem_q2_redis", "nexa_project_aurora_gateway"),
            linkedDocTitles = listOf("PostMortem_Q2_Redis.pdf", "Project_Aurora_Gateway.pdf"),
            teamName = "Security & Compliance",
            sharedCrossTeam = true
        ),
        SeedMemoryItem(
            docId = "nexa_gmail_auth_migration",
            title = "Re: OAuth2 PKCE Migration & Legacy Cookie Deprecation",
            category = MemoryCategory.DISCUSSION,
            sourceFileName = "Re_Onboarding_Auth_Migration.eml",
            pageRef = "Thread #512",
            summary = "Identity team post-migration notes warning against silent session cookie fallbacks and recommending Credential Manager + short-lived tokens.",
            content = """
                From: priya.nair@nexatech.io
                To: mobile-eng@nexatech.io, security@nexatech.io
                Subject: Re: OAuth2 PKCE Migration & Legacy Cookie Deprecation
                
                Do not fall back to long-lived static cookies on mobile clients. Use short-lived access tokens (15m) paired with hardware-backed refresh flows.
                Saved Mobile team 3 weeks of debugging token revocation loops.
            """.trimIndent(),
            pastMistakes = listOf(
                "Mixed legacy cookie auth with Bearer tokens causing silent 401 loops"
            ),
            linkedDocIds = listOf("nexa_policy_data_retention", "nexa_mobile_offline_sync"),
            linkedDocTitles = listOf("Security_Data_Retention_Policy.pdf", "Mobile_Offline_Sync_Spec.pdf"),
            teamName = "Identity & Mobile",
            sharedCrossTeam = false
        ),
        SeedMemoryItem(
            docId = "nexa_mobile_offline_sync",
            title = "Mobile Offline Delta Sync Engine Spec",
            category = MemoryCategory.PROJECT,
            sourceFileName = "Mobile_Offline_Sync_Spec.pdf",
            pageRef = "p.7",
            summary = "Cursor-based incremental sync specification for field devices with conflict resolution and exponential backoff on HTTP 429.",
            content = """
                Mobile clients synchronize workspace changes using monotonic server timestamps and ETag cursors.
                Avoid full-collection polling on app resume; batch delta updates and respect Retry-After headers.
            """.trimIndent(),
            pastMistakes = listOf(
                "Polling full dataset every 30s triggered API Gateway 429 throttling"
            ),
            linkedDocIds = listOf("nexa_gmail_auth_migration", "nexa_payments_retry_incident"),
            linkedDocTitles = listOf("Re_Onboarding_Auth_Migration.eml", "Payments_Retry_Incident.md"),
            teamName = "Identity & Mobile",
            sharedCrossTeam = false
        )
    )

    val authorizedEmployees: List<SeedEmployeeItem> = listOf(
        SeedEmployeeItem(
            docId = "emp_elena_rostova",
            email = "elena.rostova@nexatech.io",
            fullName = "Elena Rostova",
            teamName = "Infrastructure",
            roleTitle = "VP Infrastructure",
            passkey = "INFRA-4410",
            status = EmployeeStatus.ACTIVE
        ),
        SeedEmployeeItem(
            docId = "emp_marcus_vance",
            email = "marcus.vance@nexatech.io",
            fullName = "Marcus Vance",
            teamName = "Platform Engineering",
            roleTitle = "Principal Architect",
            passkey = "PLAT-8821",
            status = EmployeeStatus.ACTIVE
        ),
        SeedEmployeeItem(
            docId = "emp_priya_nair",
            email = "priya.nair@nexatech.io",
            fullName = "Priya Nair",
            teamName = "Identity & Mobile",
            roleTitle = "Staff Security Engineer",
            passkey = "SEC-3094",
            status = EmployeeStatus.ACTIVE
        ),
        SeedEmployeeItem(
            docId = "emp_david_kim",
            email = "david.kim@nexatech.io",
            fullName = "David Kim",
            teamName = "Payments Core",
            roleTitle = "Senior Backend Engineer",
            passkey = "PAY-7712",
            status = EmployeeStatus.ACTIVE
        )
    )

    val teamRadars: List<SeedTeamRadarItem> = listOf(
        SeedTeamRadarItem(
            docId = "radar_cache_stampede",
            teamName = "Platform Engineering",
            conversationSummary = "3 engineers in Platform & Aurora Gateway asked about Redis TTL spikes and replica lockups this week.",
            sharedProblemTitle = "Synchronized Cache Expiry & Thundering Herd",
            severity = RadarSeverity.HIGH,
            affectedTeams = listOf("Platform Engineering", "Infrastructure", "Payments Core"),
            recommendedFix = "Apply +/-20% TTL jitter + singleflight request coalescing per PostMortem_Q2_Redis.pdf (p.3).",
            progressPercent = 82
        ),
        SeedTeamRadarItem(
            docId = "radar_webhook_retries",
            teamName = "Payments Core",
            conversationSummary = "Payments and Billing threads flagged duplicate invoice dispatches during upstream 504 timeouts.",
            sharedProblemTitle = "Unbounded Webhook Retry Storms",
            severity = RadarSeverity.HIGH,
            affectedTeams = listOf("Payments Core", "Billing Ledger", "Checkout API"),
            recommendedFix = "Enforce X-Idempotency-Key headers + exponential backoff (1s/4s/16s) per Payments_Retry_Incident.md.",
            progressPercent = 68
        ),
        SeedTeamRadarItem(
            docId = "radar_pii_cache_policy",
            teamName = "Identity & Mobile",
            conversationSummary = "Identity & Mobile aligned on 15m PKCE tokens and delta cursor sync to prevent API 429 throttling.",
            sharedProblemTitle = "PII & Raw JWT Caching Policy Drift",
            severity = RadarSeverity.MEDIUM,
            affectedTeams = listOf("Security & Compliance", "Platform Engineering", "Identity & Mobile"),
            recommendedFix = "Hash or AES-GCM encrypt cached tokens and enforce <=24h TTL per Security_Data_Retention_Policy.pdf Sec 4.2.",
            progressPercent = 91
        )
    )
}
