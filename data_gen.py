import random

cities = ["London", "Berlin", "Paris", "Tokyo", "New York", "Mumbai", "Sydney", "Delhi", "Beijing", "Cairo"]

for i in range(1, 11):
    with open(f"city{i}.txt", "w") as file:
        for _ in range(2000000):
            city = random.choice(cities)
            temp = round(random.uniform(-20.0, 50.0), 1)
            file.write(f"{city},{temp}\n")