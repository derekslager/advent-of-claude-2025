use std::fs;
use std::path::Path;

pub fn parse_input(filename: &Path) -> Vec<(u64, u64)> {
    let content = fs::read_to_string(filename).unwrap();
    content
        .trim()
        .split(',')
        .filter_map(|part| {
            let parts: Vec<&str> = part.split('-').collect();
            if parts.len() == 2 {
                Some((parts[0].parse().unwrap(), parts[1].parse().unwrap()))
            } else {
                None
            }
        })
        .collect()
}

fn is_repeated_twice(n: u64) -> bool {
    let s = n.to_string();
    let len = s.len();
    if len % 2 != 0 {
        return false;
    }
    let half = len / 2;
    s[..half] == s[half..]
}

fn is_repeated_pattern(n: u64) -> bool {
    let s = n.to_string();
    let len = s.len();
    for pattern_len in 1..=len / 2 {
        if len % pattern_len == 0 {
            let pattern = &s[..pattern_len];
            let repetitions = len / pattern_len;
            if pattern.repeat(repetitions) == s {
                return true;
            }
        }
    }
    false
}

pub fn solve_part1(ranges: &[(u64, u64)]) -> u64 {
    let mut total = 0u64;
    for &(start, end) in ranges {
        for n in start..=end {
            if is_repeated_twice(n) {
                total += n;
            }
        }
    }
    total
}

pub fn solve_part2(ranges: &[(u64, u64)]) -> u64 {
    let mut total = 0u64;
    for &(start, end) in ranges {
        for n in start..=end {
            if is_repeated_pattern(n) {
                total += n;
            }
        }
    }
    total
}
