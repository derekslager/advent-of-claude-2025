use std::fs;
use std::path::Path;
use regex::Regex;

pub struct Machine {
    pub lights: Vec<i32>,
    pub buttons: Vec<Vec<usize>>,
    pub joltage: Vec<i64>,
}

pub fn parse_input(path: &Path) -> Vec<Machine> {
    let content = fs::read_to_string(path).unwrap();
    let lights_re = Regex::new(r"\[([.#]+)\]").unwrap();
    let btn_re = Regex::new(r"\(([0-9,]+)\)").unwrap();
    let jolt_re = Regex::new(r"\{([0-9,]+)\}").unwrap();

    content
        .lines()
        .filter(|l| !l.is_empty())
        .map(|line| {
            let lights: Vec<i32> = lights_re
                .captures(line)
                .unwrap()[1]
                .chars()
                .map(|c| if c == '#' { 1 } else { 0 })
                .collect();

            let buttons: Vec<Vec<usize>> = btn_re
                .captures_iter(line)
                .map(|cap| {
                    cap[1]
                        .split(',')
                        .map(|s| s.parse::<usize>().unwrap())
                        .collect()
                })
                .collect();

            let joltage: Vec<i64> = jolt_re
                .captures(line)
                .unwrap()[1]
                .split(',')
                .map(|s| s.parse::<i64>().unwrap())
                .collect();

            Machine { lights, buttons, joltage }
        })
        .collect()
}

fn gcd(a: i64, b: i64) -> i64 {
    let (mut a, mut b) = (a.abs(), b.abs());
    while b != 0 {
        let t = b;
        b = a % b;
        a = t;
    }
    a
}

fn solve_gf2(target: &[i32], buttons: &[Vec<usize>]) -> i32 {
    let n_lights = target.len();
    let n_buttons = buttons.len();

    if n_buttons == 0 {
        return if target.iter().all(|&t| t == 0) { 0 } else { -1 };
    }

    // Build augmented matrix [A | target]
    let mut matrix: Vec<Vec<i32>> = (0..n_lights)
        .map(|light| {
            let mut row: Vec<i32> = buttons
                .iter()
                .map(|btn| if btn.contains(&light) { 1 } else { 0 })
                .collect();
            row.push(target[light]);
            row
        })
        .collect();

    // Gaussian elimination over GF(2)
    let mut pivot_cols = Vec::new();
    let mut pivot_row = 0;

    for col in 0..n_buttons {
        let found = (pivot_row..n_lights).find(|&row| matrix[row][col] == 1);

        if let Some(found_row) = found {
            matrix.swap(pivot_row, found_row);
            pivot_cols.push(col);

            for row in 0..n_lights {
                if row != pivot_row && matrix[row][col] == 1 {
                    for c in 0..=n_buttons {
                        matrix[row][c] ^= matrix[pivot_row][c];
                    }
                }
            }
            pivot_row += 1;
        }
    }

    // Check for inconsistency
    for row in 0..n_lights {
        if (0..n_buttons).all(|c| matrix[row][c] == 0) && matrix[row][n_buttons] == 1 {
            return -1;
        }
    }

    // Find free variables
    let free_cols: Vec<usize> = (0..n_buttons)
        .filter(|c| !pivot_cols.contains(c))
        .collect();

    // Try all combinations of free variables
    let mut min_presses = i32::MAX;

    for mask in 0..(1 << free_cols.len()) {
        let mut solution = vec![0i32; n_buttons];

        // Set free variables
        for (i, &col) in free_cols.iter().enumerate() {
            solution[col] = ((mask >> i) & 1) as i32;
        }

        // Back substitute
        for (i, &col) in pivot_cols.iter().enumerate().rev() {
            let mut val = matrix[i][n_buttons];
            for c in (col + 1)..n_buttons {
                val ^= matrix[i][c] * solution[c];
            }
            solution[col] = val;
        }

        let presses: i32 = solution.iter().sum();
        min_presses = min_presses.min(presses);
    }

    if min_presses == i32::MAX { -1 } else { min_presses }
}

fn solve_integer_system(target: &[i64], buttons: &[Vec<usize>]) -> i64 {
    let n_counters = target.len();
    let n_buttons = buttons.len();

    if n_buttons == 0 {
        return if target.iter().all(|&t| t == 0) { 0 } else { -1 };
    }

    if target.iter().all(|&t| t == 0) {
        return 0;
    }

    // Build augmented matrix [A | target]
    let mut augmented: Vec<Vec<i64>> = (0..n_counters)
        .map(|counter| {
            let mut row: Vec<i64> = buttons
                .iter()
                .map(|btn| if btn.contains(&counter) { 1 } else { 0 })
                .collect();
            row.push(target[counter]);
            row
        })
        .collect();

    // Gaussian elimination with integer arithmetic
    let mut pivot_cols = Vec::new();
    let mut pivot_row = 0;

    for col in 0..n_buttons {
        if pivot_row >= n_counters {
            break;
        }

        let found = (pivot_row..n_counters).find(|&row| augmented[row][col] != 0);

        if let Some(found_row) = found {
            augmented.swap(pivot_row, found_row);
            pivot_cols.push(col);

            for row in 0..n_counters {
                if row != pivot_row && augmented[row][col] != 0 {
                    let a = augmented[pivot_row][col];
                    let b = augmented[row][col];
                    for c in 0..=n_buttons {
                        augmented[row][c] = augmented[row][c] * a - augmented[pivot_row][c] * b;
                    }
                    // Reduce by GCD
                    let mut g = 0i64;
                    for c in 0..=n_buttons {
                        g = gcd(g, augmented[row][c]);
                    }
                    if g > 1 {
                        for c in 0..=n_buttons {
                            augmented[row][c] /= g;
                        }
                    }
                }
            }
            pivot_row += 1;
        }
    }

    // Check for inconsistency
    for row in 0..n_counters {
        if (0..n_buttons).all(|c| augmented[row][c] == 0) && augmented[row][n_buttons] != 0 {
            return -1;
        }
    }

    // Find free variables
    let free_cols: Vec<usize> = (0..n_buttons)
        .filter(|c| !pivot_cols.contains(c))
        .collect();

    let max_free = target.iter().max().unwrap_or(&0) + 10;
    let mut best_result = i64::MAX;

    fn try_free_vars(
        idx: usize,
        free_vals: &mut Vec<i64>,
        current_sum: i64,
        best_result: &mut i64,
        free_cols: &[usize],
        pivot_cols: &[usize],
        augmented: &[Vec<i64>],
        n_buttons: usize,
        max_free: i64,
    ) {
        if current_sum >= *best_result {
            return;
        }

        if idx == free_cols.len() {
            let mut solution = vec![0i64; n_buttons];

            for (i, &col) in free_cols.iter().enumerate() {
                solution[col] = free_vals[i];
            }

            for (i, &col) in pivot_cols.iter().enumerate().rev() {
                let mut rhs = augmented[i][n_buttons];
                for c in (col + 1)..n_buttons {
                    rhs -= augmented[i][c] * solution[c];
                }
                let pivot = augmented[i][col];
                if rhs % pivot != 0 {
                    return;
                }
                solution[col] = rhs / pivot;
                if solution[col] < 0 {
                    return;
                }
            }

            let total: i64 = solution.iter().sum();
            if total < *best_result {
                *best_result = total;
            }
            return;
        }

        for v in 0..=max_free {
            if v + current_sum >= *best_result {
                break;
            }
            free_vals[idx] = v;
            try_free_vars(
                idx + 1,
                free_vals,
                current_sum + v,
                best_result,
                free_cols,
                pivot_cols,
                augmented,
                n_buttons,
                max_free,
            );
        }
    }

    if free_cols.len() <= 4 {
        let mut free_vals = vec![0i64; free_cols.len()];
        try_free_vars(
            0,
            &mut free_vals,
            0,
            &mut best_result,
            &free_cols,
            &pivot_cols,
            &augmented,
            n_buttons,
            max_free,
        );
    } else if free_cols.is_empty() {
        let mut solution = vec![0i64; n_buttons];
        for (i, &col) in pivot_cols.iter().enumerate().rev() {
            let mut rhs = augmented[i][n_buttons];
            for c in (col + 1)..n_buttons {
                rhs -= augmented[i][c] * solution[c];
            }
            let pivot = augmented[i][col];
            if rhs % pivot != 0 {
                return -1;
            }
            solution[col] = rhs / pivot;
            if solution[col] < 0 {
                return -1;
            }
        }
        best_result = solution.iter().sum();
    } else {
        // Random search for many free variables
        use std::collections::hash_map::DefaultHasher;
        use std::hash::{Hash, Hasher};

        for attempt in 0..10000 {
            if best_result < i64::MAX {
                break;
            }

            let mut hasher = DefaultHasher::new();
            attempt.hash(&mut hasher);
            let seed = hasher.finish();

            let free_vals: Vec<i64> = free_cols
                .iter()
                .enumerate()
                .map(|(i, _)| ((seed.wrapping_mul((i + 1) as u64)) % 50) as i64)
                .collect();

            let mut solution = vec![0i64; n_buttons];
            for (i, &col) in free_cols.iter().enumerate() {
                solution[col] = free_vals[i];
            }

            let mut valid = true;
            for (i, &col) in pivot_cols.iter().enumerate().rev() {
                let mut rhs = augmented[i][n_buttons];
                for c in (col + 1)..n_buttons {
                    rhs -= augmented[i][c] * solution[c];
                }
                let pivot = augmented[i][col];
                if rhs % pivot != 0 || rhs / pivot < 0 {
                    valid = false;
                    break;
                }
                solution[col] = rhs / pivot;
            }

            if valid {
                let total: i64 = solution.iter().sum();
                if total < best_result {
                    best_result = total;
                }
            }
        }
    }

    if best_result == i64::MAX { -1 } else { best_result }
}

pub fn solve_part1(machines: &[Machine]) -> i32 {
    machines
        .iter()
        .map(|m| solve_gf2(&m.lights, &m.buttons))
        .filter(|&p| p >= 0)
        .sum()
}

pub fn solve_part2(machines: &[Machine]) -> i64 {
    machines
        .iter()
        .map(|m| solve_integer_system(&m.joltage, &m.buttons))
        .filter(|&p| p >= 0)
        .sum()
}
