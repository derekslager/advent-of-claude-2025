use std::collections::HashSet;
use std::fs;
use std::path::Path;

pub struct Input {
    pub shape_sizes: Vec<usize>,
    pub regions: Vec<(i32, i32, Vec<i32>)>,
}

pub fn parse_input(path: &Path) -> Input {
    let content = fs::read_to_string(path).unwrap();
    let parts: Vec<&str> = content.trim().split("\n\n").collect();

    let mut shape_sizes = Vec::new();
    let mut regions = Vec::new();

    for part in parts {
        let lines: Vec<&str> = part.trim().lines().collect();
        let first_line = lines[0];

        if first_line.chars().next().unwrap().is_ascii_digit()
            && first_line.contains(':')
            && !first_line.contains('x')
        {
            // Shape definition
            let mut cells = HashSet::new();
            for (row, line) in lines[1..].iter().enumerate() {
                for (col, ch) in line.chars().enumerate() {
                    if ch == '#' {
                        cells.insert((row, col));
                    }
                }
            }
            shape_sizes.push(cells.len());
        } else {
            // Region definitions
            for line in lines {
                if line.contains('x') && line.contains(':') {
                    let parts: Vec<&str> = line.split(':').collect();
                    let dims: Vec<i32> = parts[0].split('x').map(|s| s.parse().unwrap()).collect();
                    let quantities: Vec<i32> = parts[1]
                        .trim()
                        .split_whitespace()
                        .map(|s| s.parse().unwrap())
                        .collect();
                    regions.push((dims[0], dims[1], quantities));
                }
            }
        }
    }

    Input {
        shape_sizes,
        regions,
    }
}

pub fn solve_part1(input: &Input) -> i32 {
    let mut count = 0;

    for (w, h, quantities) in &input.regions {
        let total_cells: usize = quantities
            .iter()
            .enumerate()
            .map(|(i, &q)| (q as usize) * input.shape_sizes[i])
            .sum();

        if total_cells <= (*w as usize) * (*h as usize) {
            count += 1;
        }
    }

    count
}

pub fn solve_part2(input: &Input) -> i32 {
    solve_part1(input)
}
