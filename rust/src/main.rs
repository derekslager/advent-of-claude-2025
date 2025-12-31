mod day1;
mod day2;
mod day3;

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
}
