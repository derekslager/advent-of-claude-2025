use std::collections::HashMap;
use std::collections::HashSet;
use std::fs;
use std::path::Path;

pub fn parse_input(path: &Path) -> Vec<String> {
    fs::read_to_string(path)
        .unwrap()
        .lines()
        .filter(|l| !l.is_empty())
        .map(|l| l.to_string())
        .collect()
}

fn find_start(grid: &[String]) -> Option<(usize, usize)> {
    for (r, row) in grid.iter().enumerate() {
        for (c, ch) in row.chars().enumerate() {
            if ch == 'S' {
                return Some((r, c));
            }
        }
    }
    None
}

pub fn solve_part1(grid: &[String]) -> usize {
    let rows = grid.len();
    let cols = grid.first().map_or(0, |r| r.len());
    let start = match find_start(grid) {
        Some(s) => s,
        None => return 0,
    };

    let mut beam_positions: HashSet<usize> = HashSet::new();
    beam_positions.insert(start.1);
    let mut splits = 0;
    let mut r = start.0;

    while r < rows - 1 && !beam_positions.is_empty() {
        r += 1;
        let mut new_positions = HashSet::new();

        for &c in &beam_positions {
            if c >= cols {
                continue;
            }
            let row = &grid[r];
            let ch = row.chars().nth(c).unwrap_or('.');
            if ch == '^' {
                splits += 1;
                if c > 0 {
                    new_positions.insert(c - 1);
                }
                if c + 1 < cols {
                    new_positions.insert(c + 1);
                }
            } else {
                new_positions.insert(c);
            }
        }

        beam_positions = new_positions;
    }

    splits
}

pub fn solve_part2(grid: &[String]) -> u64 {
    let rows = grid.len();
    let cols = grid.first().map_or(0, |r| r.len());
    let start = match find_start(grid) {
        Some(s) => s,
        None => return 0,
    };

    let mut timeline_counts: HashMap<usize, u64> = HashMap::new();
    timeline_counts.insert(start.1, 1);

    let mut r = start.0;

    while r < rows - 1 && !timeline_counts.is_empty() {
        r += 1;
        let mut new_counts: HashMap<usize, u64> = HashMap::new();

        for (&c, &count) in &timeline_counts {
            if c >= cols {
                continue;
            }
            let row = &grid[r];
            let ch = row.chars().nth(c).unwrap_or('.');
            if ch == '^' {
                if c > 0 {
                    *new_counts.entry(c - 1).or_insert(0) += count;
                }
                if c + 1 < cols {
                    *new_counts.entry(c + 1).or_insert(0) += count;
                }
            } else {
                *new_counts.entry(c).or_insert(0) += count;
            }
        }

        timeline_counts = new_counts;
    }

    timeline_counts.values().sum()
}
