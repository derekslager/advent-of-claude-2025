CXX = g++
CXXFLAGS = -std=c++17 -O2 -Wall

all: day1 day2 day3

day1: day1.cpp
	$(CXX) $(CXXFLAGS) -o day1 day1.cpp

day2: day2.cpp
	$(CXX) $(CXXFLAGS) -o day2 day2.cpp

day3: day3.cpp
	$(CXX) $(CXXFLAGS) -o day3 day3.cpp

run: all
	./day1
	./day2
	./day3

test: all
	@echo "Testing Day 1..."
	@./day1 | head -1 | grep -q "Part 1: 1150" && echo "Day 1 Part 1: PASSED" || echo "Day 1 Part 1: FAILED"
	@./day1 | tail -1 | grep -q "Part 2: 6738" && echo "Day 1 Part 2: PASSED" || echo "Day 1 Part 2: FAILED"
	@echo "Testing Day 2..."
	@./day2 | head -1 | grep -q "Part 1: 19219508902" && echo "Day 2 Part 1: PASSED" || echo "Day 2 Part 1: FAILED"
	@./day2 | tail -1 | grep -q "Part 2: 27180728081" && echo "Day 2 Part 2: PASSED" || echo "Day 2 Part 2: FAILED"
	@echo "Testing Day 3..."
	@./day3 | head -1 | grep -q "Part 1: 17092" && echo "Day 3 Part 1: PASSED" || echo "Day 3 Part 1: FAILED"
	@./day3 | tail -1 | grep -q "Part 2: 170147128753455" && echo "Day 3 Part 2: PASSED" || echo "Day 3 Part 2: FAILED"

clean:
	rm -f day1 day2 day3

.PHONY: all run test clean
