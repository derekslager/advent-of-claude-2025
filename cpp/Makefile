CXX = g++
CXXFLAGS = -std=c++17 -O2 -Wall

all: day1 day2 day3 day4 day5 day6 day7 day8 day9 day10 day11 day12

day1: day1.cpp
	$(CXX) $(CXXFLAGS) -o day1 day1.cpp

day2: day2.cpp
	$(CXX) $(CXXFLAGS) -o day2 day2.cpp

day3: day3.cpp
	$(CXX) $(CXXFLAGS) -o day3 day3.cpp

day4: day4.cpp
	$(CXX) $(CXXFLAGS) -o day4 day4.cpp

day5: day5.cpp
	$(CXX) $(CXXFLAGS) -o day5 day5.cpp

day6: day6.cpp
	$(CXX) $(CXXFLAGS) -o day6 day6.cpp

day7: day7.cpp
	$(CXX) $(CXXFLAGS) -o day7 day7.cpp

day8: day8.cpp
	$(CXX) $(CXXFLAGS) -o day8 day8.cpp

day9: day9.cpp
	$(CXX) $(CXXFLAGS) -o day9 day9.cpp

day10: day10.cpp
	$(CXX) $(CXXFLAGS) -o day10 day10.cpp

day11: day11.cpp
	$(CXX) $(CXXFLAGS) -o day11 day11.cpp

day12: day12.cpp
	$(CXX) $(CXXFLAGS) -o day12 day12.cpp

run: all
	./day1
	./day2
	./day3
	./day4
	./day5
	./day6
	./day7
	./day8
	./day9
	./day10
	./day11
	./day12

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
	@echo "Testing Day 4..."
	@./day4 | head -1 | grep -q "Part 1: 1376" && echo "Day 4 Part 1: PASSED" || echo "Day 4 Part 1: FAILED"
	@./day4 | tail -1 | grep -q "Part 2: 8587" && echo "Day 4 Part 2: PASSED" || echo "Day 4 Part 2: FAILED"
	@echo "Testing Day 5..."
	@./day5 | head -1 | grep -q "Part 1: 874" && echo "Day 5 Part 1: PASSED" || echo "Day 5 Part 1: FAILED"
	@./day5 | tail -1 | grep -q "Part 2: 348548952146313" && echo "Day 5 Part 2: PASSED" || echo "Day 5 Part 2: FAILED"
	@echo "Testing Day 6..."
	@./day6 | head -1 | grep -q "Part 1: 6100348226985" && echo "Day 6 Part 1: PASSED" || echo "Day 6 Part 1: FAILED"
	@./day6 | tail -1 | grep -q "Part 2: 12377473011151" && echo "Day 6 Part 2: PASSED" || echo "Day 6 Part 2: FAILED"
	@echo "Testing Day 7..."
	@./day7 | head -1 | grep -q "Part 1: 1524" && echo "Day 7 Part 1: PASSED" || echo "Day 7 Part 1: FAILED"
	@./day7 | tail -1 | grep -q "Part 2: 32982105837605" && echo "Day 7 Part 2: PASSED" || echo "Day 7 Part 2: FAILED"
	@echo "Testing Day 8..."
	@./day8 | head -1 | grep -q "Part 1: 50568" && echo "Day 8 Part 1: PASSED" || echo "Day 8 Part 1: FAILED"
	@./day8 | tail -1 | grep -q "Part 2: 36045012" && echo "Day 8 Part 2: PASSED" || echo "Day 8 Part 2: FAILED"
	@echo "Testing Day 9..."
	@./day9 | head -1 | grep -q "Part 1: 4777824480" && echo "Day 9 Part 1: PASSED" || echo "Day 9 Part 1: FAILED"
	@./day9 | tail -1 | grep -q "Part 2: 1542119040" && echo "Day 9 Part 2: PASSED" || echo "Day 9 Part 2: FAILED"
	@echo "Testing Day 10..."
	@./day10 | head -1 | grep -q "Part 1: 419" && echo "Day 10 Part 1: PASSED" || echo "Day 10 Part 1: FAILED"
	@./day10 | tail -1 | grep -q "Part 2: 18369" && echo "Day 10 Part 2: PASSED" || echo "Day 10 Part 2: FAILED"
	@echo "Testing Day 11..."
	@./day11 | head -1 | grep -q "Part 1: 690" && echo "Day 11 Part 1: PASSED" || echo "Day 11 Part 1: FAILED"
	@./day11 | tail -1 | grep -q "Part 2: 557332758684000" && echo "Day 11 Part 2: PASSED" || echo "Day 11 Part 2: FAILED"
	@echo "Testing Day 12..."
	@./day12 | head -1 | grep -q "Part 1: 443" && echo "Day 12 Part 1: PASSED" || echo "Day 12 Part 1: FAILED"

clean:
	rm -f day1 day2 day3 day4 day5 day6 day7 day8 day9 day10 day11 day12

.PHONY: all run test clean
