# Grafana Dashboard Queries for Tenant Journey Tracking

## Dashboard Variables
- `$tenant_id` - Custom variable (user input) for tenant selection
- `$service` - Query variable from Loki labels: `label_values(app)`

## Panel 1: Tenant Logs (All Services)
**Type:** Logs  
**Data Source:** Loki  
**Query:**
```logql
{app=~"$service"} | json | tenant_id="$tenant_id"
```

## Panel 2: Error Logs for Specific Tenant in Logistics Service
**Type:** Logs  
**Data Source:** Loki  
**Query:**
```logql
{app="logistics-service", level="ERROR"} | json | tenant_id="AcmeCorp"
```

## Panel 3: Tenant Activity Across All Services
**Type:** Logs  
**Data Source:** Loki  
**Query:**
```logql
{app=~".+"} | json | tenant_id="$tenant_id"
```

## Panel 4: Request Rate by Tenant
**Type:** Graph  
**Data Source:** Prometheus  
**Query:**
```promql
sum(rate(http_server_requests_seconds_count{tenant_id="$tenant_id"}[5m])) by (service)
```

## Panel 5: Error Rate by Tenant
**Type:** Graph  
**Data Source:** Prometheus  
**Query:**
```promql
sum(rate(http_server_requests_seconds_count{tenant_id="$tenant_id",status=~"5.."}[5m])) by (service)
```

## Panel 6: Distributed Traces
**Type:** Traces  
**Data Source:** Tempo/Zipkin  
**Filter:** `tenant_id = $tenant_id`

## Panel 7: Average Response Time by Service
**Type:** Graph  
**Data Source:** Prometheus  
**Query:**
```promql
avg(rate(http_server_requests_seconds_sum{tenant_id="$tenant_id"}[5m])) 
/ 
avg(rate(http_server_requests_seconds_count{tenant_id="$tenant_id"}[5m])) 
by (service)
```

## Usage Example

Filter logs for tenant "AcmeCorp" in Digital Factory Service:
```logql
{app="digital-factory-service"} | json | tenant_id="AcmeCorp"
```

View all database-related errors for a tenant:
```logql
{app=~".+"} | json | tenant_id="TechCorp" | line_format "{{.message}}" |~ "(?i)database|sql|jdbc"
```
