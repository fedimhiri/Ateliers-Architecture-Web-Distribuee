# Requires PowerShell 7+.
$ErrorActionPreference = 'Stop'
function Call-Api([string]$Method,[string]$Url,[int]$Expected,$Body=$null) {
    $params = @{ Method=$Method; Uri=$Url; SkipHttpErrorCheck=$true; TimeoutSec=15 }
    if ($null -ne $Body) { $params.ContentType='application/json'; $params.Body=($Body | ConvertTo-Json -Depth 8 -Compress) }
    $r=Invoke-WebRequest @params
    if ([int]$r.StatusCode -ne $Expected) { throw "$Method $Url expected $Expected, got $($r.StatusCode): $($r.Content)" }
    Write-Host "PASS $Method $Url -> $Expected" -ForegroundColor Green
    if ($r.Content) { Write-Host $r.Content; return ($r.Content | ConvertFrom-Json) }
}
$tag=[guid]::NewGuid().ToString('N').Substring(0,10)
$c=Call-Api POST 'http://localhost:8081/mic1/candidates' 201 @{firstname='Badia';lastname='Test';email="atelier-$tag@example.com";address=@{street='Avenue Habib Bourguiba';houseNumber='12B';zipCode='1001'}}
$cat=Call-Api POST 'http://localhost:8082/api/categories' 201 @{name="Atelier-$tag";description='Test'}
$job=Call-Api POST 'http://localhost:8082/api/jobs' 201 @{name="Backend-$tag";description='Test OpenFeign';available=$true;date=(Get-Date -Format yyyy-MM-dd);categoryId=$cat.id}
$url='http://localhost:8085/mic3/candidature/applications'
$body=@{candidateId=$c.id;jobId=$job.id;motivation='Backend Java'}
$null=Call-Api GET "http://localhost:8085/mic3/candidature/candidat/$($c.id)" 200
$app=Call-Api POST $url 201 $body
$null=Call-Api POST $url 409 $body
$null=Call-Api GET "$url/$($app.id)" 200
$null=Call-Api GET "${url}?candidateId=$($c.id)&jobId=$($job.id)" 200
$null=Call-Api PUT "$url/$($app.id)" 200 @{motivation='Updated motivation'}
$null=Call-Api DELETE "$url/$($app.id)" 204
$null=Call-Api PATCH "http://localhost:8082/api/jobs/$($job.id)/availability?available=false" 200
$null=Call-Api POST $url 409 $body
$null=Call-Api PATCH "http://localhost:8082/api/jobs/$($job.id)/availability?available=true" 200
$null=Call-Api POST $url 404 @{candidateId=9223372036854775807;jobId=$job.id;motivation='Missing candidate'}
$null=Call-Api POST $url 400 @{candidateId=$c.id;jobId=$job.id;motivation='Future';applicationDate=(Get-Date).AddDays(1).ToString('yyyy-MM-dd')}
Write-Host "For 503 test: stop candidate and repeat POST $url with body:"; $body | ConvertTo-Json
