
$baseUrl = "http://localhost:8080/api/questions"

# Check existing Aptitude questions
$existing = Invoke-RestMethod -Uri "$baseUrl/exam/5" -Method Get

if (@($existing).Count -ne 1) {
    Write-Host "Expected 1 existing Aptitude question. Found $(@($existing).Count). Stopping to avoid duplicates." -ForegroundColor Red
    exit
}

$questions = @(
    @{ examId=5; questionText="What is 25% of 200?"; optionA="25"; optionB="40"; optionC="50"; optionD="75"; correctOption="C"; marks=1 },
    @{ examId=5; questionText="A product costs Rs. 500 and is sold for Rs. 600. What is the profit?"; optionA="Rs. 50"; optionB="Rs. 100"; optionC="Rs. 150"; optionD="Rs. 200"; correctOption="B"; marks=1 },
    @{ examId=5; questionText="A person buys an item for Rs. 800 and sells it for Rs. 720. What is the loss percentage?"; optionA="5%"; optionB="10%"; optionC="15%"; optionD="20%"; correctOption="B"; marks=1 },
    @{ examId=5; questionText="Find the simple interest on Rs. 1000 at 5% per annum for 2 years."; optionA="Rs. 50"; optionB="Rs. 100"; optionC="Rs. 150"; optionD="Rs. 200"; correctOption="B"; marks=1 },
    @{ examId=5; questionText="Simplify the ratio 20:30."; optionA="1:2"; optionB="2:3"; optionC="3:4"; optionD="4:5"; correctOption="B"; marks=1 },
    @{ examId=5; questionText="Find the average of 10, 20, 30 and 40."; optionA="20"; optionB="25"; optionC="30"; optionD="35"; correctOption="B"; marks=1 },
    @{ examId=5; questionText="If 5 workers complete a job in 10 days, how many days will 10 workers take at the same rate?"; optionA="2"; optionB="5"; optionC="10"; optionD="20"; correctOption="B"; marks=1 },
    @{ examId=5; questionText="A car travels 120 km in 2 hours. What is its average speed?"; optionA="40 km/h"; optionB="50 km/h"; optionC="60 km/h"; optionD="80 km/h"; correctOption="C"; marks=1 },
    @{ examId=5; questionText="Find the next number: 2, 4, 8, 16, __."; optionA="20"; optionB="24"; optionC="30"; optionD="32"; correctOption="D"; marks=1 },
    @{ examId=5; questionText="Find the next number: 5, 10, 15, 20, __."; optionA="22"; optionB="25"; optionC="30"; optionD="35"; correctOption="B"; marks=1 },
    @{ examId=5; questionText="If 3 pens cost Rs. 30, what is the cost of 7 pens at the same rate?"; optionA="Rs. 60"; optionB="Rs. 70"; optionC="Rs. 80"; optionD="Rs. 90"; correctOption="B"; marks=1 },
    @{ examId=5; questionText="A number is increased from 80 to 100. What is the percentage increase?"; optionA="20%"; optionB="25%"; optionC="30%"; optionD="40%"; correctOption="B"; marks=1 },
    @{ examId=5; questionText="A train travels 180 km in 3 hours. How far will it travel in 5 hours at the same speed?"; optionA="240 km"; optionB="270 km"; optionC="300 km"; optionD="360 km"; correctOption="C"; marks=1 },
    @{ examId=5; questionText="If x + 15 = 40, what is the value of x?"; optionA="15"; optionB="20"; optionC="25"; optionD="30"; correctOption="C"; marks=1 },
    @{ examId=5; questionText="What is the smallest prime number?"; optionA="0"; optionB="1"; optionC="2"; optionD="3"; correctOption="C"; marks=1 },
    @{ examId=5; questionText="A shop gives a 10% discount on an item priced at Rs. 1000. What is the selling price?"; optionA="Rs. 800"; optionB="Rs. 850"; optionC="Rs. 900"; optionD="Rs. 950"; correctOption="C"; marks=1 },
    @{ examId=5; questionText="If 12 men can complete a task in 6 days, how many days will 4 men take at the same rate?"; optionA="12"; optionB="15"; optionC="18"; optionD="24"; correctOption="C"; marks=1 },
    @{ examId=5; questionText="Find the missing number: 1, 4, 9, 16, __."; optionA="20"; optionB="24"; optionC="25"; optionD="36"; correctOption="C"; marks=1 },
    @{ examId=5; questionText="A father is 40 years old and his son is 10 years old. What is the ratio of their ages?"; optionA="2:1"; optionB="3:1"; optionC="4:1"; optionD="5:1"; correctOption="C"; marks=1 }
)

foreach ($q in $questions) {
    try {
        $body = $q | ConvertTo-Json
        Invoke-RestMethod -Uri $baseUrl -Method Post -ContentType "application/json" -Body $body | Out-Null
        Write-Host "Added: $($q.questionText)" -ForegroundColor Green
    }
    catch {
        Write-Host "Error adding: $($q.questionText)" -ForegroundColor Red
        Write-Host $_.Exception.Message
        exit
    }
}

$final = Invoke-RestMethod -Uri "$baseUrl/exam/5" -Method Get
Write-Host "`nFinal Aptitude question count: $(@($final).Count)" -ForegroundColor Cyan
