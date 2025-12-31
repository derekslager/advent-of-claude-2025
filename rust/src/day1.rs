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

fn parse_rotation(rot: &str) -> (i32, i32) {
    let direction = &rot[0..1];
    let amount: i32 = rot[1..].parse().unwrap();
    let sign = if direction == "R" { 1 } else { -1 };
    (sign, amount)
}

pub fn solve_part1(rotations: &[String]) -> i32 {
    let mut pos = 50i32;
    let mut count = 0;
    for rot in rotations {
        let (sign, amount) = parse_rotation(rot);
        pos = ((pos + sign * amount) % 100 + 100) % 100;
        if pos == 0 {
            count += 1;
        }
    }
    count
}

pub fn solve_part2(rotations: &[String]) -> i32 {
    let mut pos = 50i32;
    let mut count = 0;
    for rot in rotations {
        let (sign, amount) = parse_rotation(rot);
        for _ in 0..amount {
            pos = ((pos + sign) % 100 + 100) % 100;
            if pos == 0 {
                count += 1;
            }
        }
    }
    count
}
