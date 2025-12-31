mod day1;
mod day2;
mod day3;
mod day4;
mod day5;
mod day6;
mod day7;
mod day8;
mod day9;
mod day10;
mod day11;
mod day12;

use std::path::Path;
use std::time::Instant;

fn main() {
    let resources = Path::new(env!("CARGO_MANIFEST_DIR")).parent().unwrap().join("resources");

    println!("=== Day 1 ===");
    let input = day1::parse_input(&resources.join("day1-input.txt"));
    let start = Instant::now();
    let p1 = day1::solve_part1(&input);
    let t1 = start.elapsed();
    let start = Instant::now();
    let p2 = day1::solve_part2(&input);
    let t2 = start.elapsed();
    println!("Part 1: {} ({:.2?})", p1, t1);
    println!("Part 2: {} ({:.2?})", p2, t2);

    println!("\n=== Day 2 ===");
    let input = day2::parse_input(&resources.join("day2-input.txt"));
    let start = Instant::now();
    let p1 = day2::solve_part1(&input);
    let t1 = start.elapsed();
    let start = Instant::now();
    let p2 = day2::solve_part2(&input);
    let t2 = start.elapsed();
    println!("Part 1: {} ({:.2?})", p1, t1);
    println!("Part 2: {} ({:.2?})", p2, t2);

    println!("\n=== Day 3 ===");
    let input = day3::parse_input(&resources.join("day3-input.txt"));
    let start = Instant::now();
    let p1 = day3::solve_part1(&input);
    let t1 = start.elapsed();
    let start = Instant::now();
    let p2 = day3::solve_part2(&input);
    let t2 = start.elapsed();
    println!("Part 1: {} ({:.2?})", p1, t1);
    println!("Part 2: {} ({:.2?})", p2, t2);

    println!("\n=== Day 4 ===");
    let input = day4::parse_input(&resources.join("day4-input.txt"));
    let start = Instant::now();
    let p1 = day4::solve_part1(&input);
    let t1 = start.elapsed();
    let start = Instant::now();
    let p2 = day4::solve_part2(&input);
    let t2 = start.elapsed();
    println!("Part 1: {} ({:.2?})", p1, t1);
    println!("Part 2: {} ({:.2?})", p2, t2);

    println!("\n=== Day 5 ===");
    let (ranges, ids) = day5::parse_input(&resources.join("day5-input.txt"));
    let start = Instant::now();
    let p1 = day5::solve_part1(&ranges, &ids);
    let t1 = start.elapsed();
    let start = Instant::now();
    let p2 = day5::solve_part2(&ranges);
    let t2 = start.elapsed();
    println!("Part 1: {} ({:.2?})", p1, t1);
    println!("Part 2: {} ({:.2?})", p2, t2);

    println!("\n=== Day 6 ===");
    let input = day6::parse_input(&resources.join("day6-input.txt"));
    let start = Instant::now();
    let p1 = day6::solve_part1(&input);
    let t1 = start.elapsed();
    let start = Instant::now();
    let p2 = day6::solve_part2(&input);
    let t2 = start.elapsed();
    println!("Part 1: {} ({:.2?})", p1, t1);
    println!("Part 2: {} ({:.2?})", p2, t2);

    println!("\n=== Day 7 ===");
    let input = day7::parse_input(&resources.join("day7-input.txt"));
    let start = Instant::now();
    let p1 = day7::solve_part1(&input);
    let t1 = start.elapsed();
    let start = Instant::now();
    let p2 = day7::solve_part2(&input);
    let t2 = start.elapsed();
    println!("Part 1: {} ({:.2?})", p1, t1);
    println!("Part 2: {} ({:.2?})", p2, t2);

    println!("\n=== Day 8 ===");
    let input = day8::parse_input(&resources.join("day8-input.txt"));
    let start = Instant::now();
    let p1 = day8::solve_part1(&input);
    let t1 = start.elapsed();
    let start = Instant::now();
    let p2 = day8::solve_part2(&input);
    let t2 = start.elapsed();
    println!("Part 1: {} ({:.2?})", p1, t1);
    println!("Part 2: {} ({:.2?})", p2, t2);

    println!("\n=== Day 9 ===");
    let input = day9::parse_input(&resources.join("day9-input.txt"));
    let start = Instant::now();
    let p1 = day9::solve_part1(&input);
    let t1 = start.elapsed();
    let start = Instant::now();
    let p2 = day9::solve_part2(&input);
    let t2 = start.elapsed();
    println!("Part 1: {} ({:.2?})", p1, t1);
    println!("Part 2: {} ({:.2?})", p2, t2);

    println!("\n=== Day 10 ===");
    let input = day10::parse_input(&resources.join("day10-input.txt"));
    let start = Instant::now();
    let p1 = day10::solve_part1(&input);
    let t1 = start.elapsed();
    let start = Instant::now();
    let p2 = day10::solve_part2(&input);
    let t2 = start.elapsed();
    println!("Part 1: {} ({:.2?})", p1, t1);
    println!("Part 2: {} ({:.2?})", p2, t2);

    println!("\n=== Day 11 ===");
    let input = day11::parse_input(&resources.join("day11-input.txt"));
    let start = Instant::now();
    let p1 = day11::solve_part1(&input);
    let t1 = start.elapsed();
    let start = Instant::now();
    let p2 = day11::solve_part2(&input);
    let t2 = start.elapsed();
    println!("Part 1: {} ({:.2?})", p1, t1);
    println!("Part 2: {} ({:.2?})", p2, t2);

    println!("\n=== Day 12 ===");
    let input = day12::parse_input(&resources.join("day12-input.txt"));
    let start = Instant::now();
    let p1 = day12::solve_part1(&input);
    let t1 = start.elapsed();
    println!("Part 1: {} ({:.2?})", p1, t1);
}

#[cfg(test)]
mod tests {
    use super::*;

    fn resources() -> std::path::PathBuf {
        Path::new(env!("CARGO_MANIFEST_DIR")).parent().unwrap().join("resources")
    }

    #[test]
    fn test_day1() {
        let input = day1::parse_input(&resources().join("day1-input.txt"));
        assert_eq!(day1::solve_part1(&input), 1150);
        assert_eq!(day1::solve_part2(&input), 6738);
    }

    #[test]
    fn test_day2() {
        let input = day2::parse_input(&resources().join("day2-input.txt"));
        assert_eq!(day2::solve_part1(&input), 19219508902);
        assert_eq!(day2::solve_part2(&input), 27180728081);
    }

    #[test]
    fn test_day3() {
        let input = day3::parse_input(&resources().join("day3-input.txt"));
        assert_eq!(day3::solve_part1(&input), 17092);
        assert_eq!(day3::solve_part2(&input), 170147128753455);
    }

    #[test]
    fn test_day4() {
        let input = day4::parse_input(&resources().join("day4-input.txt"));
        assert_eq!(day4::solve_part1(&input), 1376);
        assert_eq!(day4::solve_part2(&input), 8587);
    }

    #[test]
    fn test_day5() {
        let (ranges, ids) = day5::parse_input(&resources().join("day5-input.txt"));
        assert_eq!(day5::solve_part1(&ranges, &ids), 874);
        assert_eq!(day5::solve_part2(&ranges), 348548952146313);
    }

    #[test]
    fn test_day6() {
        let input = day6::parse_input(&resources().join("day6-input.txt"));
        assert_eq!(day6::solve_part1(&input), 6100348226985);
        assert_eq!(day6::solve_part2(&input), 12377473011151);
    }

    #[test]
    fn test_day7() {
        let input = day7::parse_input(&resources().join("day7-input.txt"));
        assert_eq!(day7::solve_part1(&input), 1524);
        assert_eq!(day7::solve_part2(&input), 32982105837605);
    }

    #[test]
    fn test_day8() {
        let input = day8::parse_input(&resources().join("day8-input.txt"));
        assert_eq!(day8::solve_part1(&input), 50568);
        assert_eq!(day8::solve_part2(&input), 36045012);
    }

    #[test]
    fn test_day9() {
        let input = day9::parse_input(&resources().join("day9-input.txt"));
        assert_eq!(day9::solve_part1(&input), 4777824480);
        assert_eq!(day9::solve_part2(&input), 1542119040);
    }

    #[test]
    fn test_day10() {
        let input = day10::parse_input(&resources().join("day10-input.txt"));
        assert_eq!(day10::solve_part1(&input), 419);
        assert_eq!(day10::solve_part2(&input), 18369);
    }

    #[test]
    fn test_day11() {
        let input = day11::parse_input(&resources().join("day11-input.txt"));
        assert_eq!(day11::solve_part1(&input), 690);
        assert_eq!(day11::solve_part2(&input), 557332758684000);
    }

    #[test]
    fn test_day12() {
        let input = day12::parse_input(&resources().join("day12-input.txt"));
        assert_eq!(day12::solve_part1(&input), 443);
    }
}
