use std::fs;
use std::path::Path;

pub fn parse_input(filename: &Path) -> Vec<String> {
    fs::read_to_string(filename)
        .unwrap()
        .lines()
        .filter(|l| !l.is_empty())
        .map(String::from)
        .collect()
}

fn max_joltage_2(bank: &str) -> u32 {
    let chars: Vec<char> = bank.chars().collect();
    let n = chars.len();
    let mut max_val = 0u32;
    for i in 0..n {
        for j in (i + 1)..n {
            let val = chars[i].to_digit(10).unwrap() * 10 + chars[j].to_digit(10).unwrap();
            max_val = max_val.max(val);
        }
    }
    max_val
}

fn max_joltage_12(bank: &str) -> u64 {
    let chars: Vec<char> = bank.chars().collect();
    let n = chars.len();
    let mut result = Vec::with_capacity(12);
    let mut start = 0usize;

    for i in 0..12 {
        let remaining_picks = 12 - i - 1;
        let mut best_digit = '0';
        let mut best_idx = 0;
        let end = n - remaining_picks;

        for j in start..end {
            if chars[j] > best_digit {
                best_digit = chars[j];
                best_idx = j;
            }
        }
        result.push(best_digit);
        start = best_idx + 1;
    }

    result.iter().collect::<String>().parse().unwrap()
}

pub fn solve_part1(banks: &[String]) -> u32 {
    banks.iter().map(|b| max_joltage_2(b)).sum()
}

pub fn solve_part2(banks: &[String]) -> u64 {
    banks.iter().map(|b| max_joltage_12(b)).sum()
}
