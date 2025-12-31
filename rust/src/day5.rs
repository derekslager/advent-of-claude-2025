use std::fs;
use std::path::Path;

pub fn parse_input(path: &Path) -> (Vec<(u64, u64)>, Vec<u64>) {
    let content = fs::read_to_string(path).unwrap();
    let parts: Vec<&str> = content.trim().split("\n\n").collect();

    let ranges: Vec<(u64, u64)> = parts[0]
        .lines()
        .filter(|l| l.contains('-'))
        .map(|l| {
            let mut parts = l.split('-');
            let a: u64 = parts.next().unwrap().parse().unwrap();
            let b: u64 = parts.next().unwrap().parse().unwrap();
            (a, b)
        })
        .collect();

    let ids: Vec<u64> = if parts.len() > 1 {
        parts[1]
            .lines()
            .filter(|l| !l.trim().is_empty())
            .map(|l| l.trim().parse().unwrap())
            .collect()
    } else {
        vec![]
    };

    (ranges, ids)
}

pub fn solve_part1(ranges: &[(u64, u64)], ids: &[u64]) -> usize {
    ids.iter()
        .filter(|&id| ranges.iter().any(|&(start, end)| *id >= start && *id <= end))
        .count()
}

pub fn solve_part2(ranges: &[(u64, u64)]) -> u64 {
    let mut sorted: Vec<(u64, u64)> = ranges.to_vec();
    sorted.sort_by_key(|&(a, _)| a);

    let mut merged: Vec<(u64, u64)> = vec![];
    for (start, end) in sorted {
        if let Some(last) = merged.last_mut() {
            if start <= last.1 + 1 {
                last.1 = last.1.max(end);
            } else {
                merged.push((start, end));
            }
        } else {
            merged.push((start, end));
        }
    }

    merged.iter().map(|&(start, end)| end - start + 1).sum()
}
