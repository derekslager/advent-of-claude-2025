use std::collections::HashSet;
use std::fs;
use std::path::Path;

pub fn parse_input(path: &Path) -> Vec<Vec<char>> {
    fs::read_to_string(path)
        .unwrap()
        .lines()
        .filter(|l| !l.is_empty())
        .map(|l| l.chars().collect())
        .collect()
}

fn count_neighbors(grid: &[Vec<char>], row: usize, col: usize) -> usize {
    let rows = grid.len();
    let cols = grid[0].len();
    let mut count = 0;
    for dr in -1i32..=1 {
        for dc in -1i32..=1 {
            if dr == 0 && dc == 0 {
                continue;
            }
            let nr = row as i32 + dr;
            let nc = col as i32 + dc;
            if nr >= 0 && nr < rows as i32 && nc >= 0 && nc < cols as i32 {
                if grid[nr as usize][nc as usize] == '@' {
                    count += 1;
                }
            }
        }
    }
    count
}

fn find_accessible(grid: &[Vec<char>]) -> HashSet<(usize, usize)> {
    let mut accessible = HashSet::new();
    for (r, row) in grid.iter().enumerate() {
        for (c, &ch) in row.iter().enumerate() {
            if ch == '@' && count_neighbors(grid, r, c) < 4 {
                accessible.insert((r, c));
            }
        }
    }
    accessible
}

pub fn solve_part1(grid: &[Vec<char>]) -> usize {
    find_accessible(grid).len()
}

pub fn solve_part2(grid: &[Vec<char>]) -> usize {
    let mut grid: Vec<Vec<char>> = grid.iter().cloned().collect();
    let mut total = 0;
    loop {
        let accessible = find_accessible(&grid);
        if accessible.is_empty() {
            break;
        }
        total += accessible.len();
        for (r, c) in accessible {
            grid[r][c] = '.';
        }
    }
    total
}
