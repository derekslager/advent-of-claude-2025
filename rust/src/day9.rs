use std::fs;
use std::path::Path;

pub fn parse_input(path: &Path) -> Vec<(i64, i64)> {
    fs::read_to_string(path)
        .unwrap()
        .lines()
        .filter(|l| !l.is_empty())
        .map(|l| {
            let parts: Vec<i64> = l.split(',').map(|s| s.parse().unwrap()).collect();
            (parts[0], parts[1])
        })
        .collect()
}

pub fn solve_part1(points: &[(i64, i64)]) -> i64 {
    let mut max_area = 0i64;
    let n = points.len();

    for i in 0..n {
        for j in (i + 1)..n {
            let (x1, y1) = points[i];
            let (x2, y2) = points[j];
            let area = ((x2 - x1).abs() + 1) * ((y2 - y1).abs() + 1);
            max_area = max_area.max(area);
        }
    }

    max_area
}

pub fn solve_part2(points: &[(i64, i64)]) -> i64 {
    let n = points.len();

    // Build vertical segments
    let mut vertical_segments: Vec<(i64, i64, i64)> = Vec::new();
    for i in 0..n {
        let (x1, y1) = points[i];
        let (x2, y2) = points[(i + 1) % n];
        if x1 == x2 {
            vertical_segments.push((x1, y1.min(y2), y1.max(y2)));
        }
    }
    vertical_segments.sort();

    let point_inside = |px: i64, py: i64| -> bool {
        let mut crossings = 0;
        for &(x, y_min, y_max) in &vertical_segments {
            if x > px && y_min < py && py < y_max {
                crossings += 1;
            }
        }
        crossings % 2 == 1
    };

    let point_on_boundary = |px: i64, py: i64| -> bool {
        for i in 0..n {
            let (x1, y1) = points[i];
            let (x2, y2) = points[(i + 1) % n];
            if x1 == x2 {
                if px == x1 && py >= y1.min(y2) && py <= y1.max(y2) {
                    return true;
                }
            } else if py == y1 && px >= x1.min(x2) && px <= x1.max(x2) {
                return true;
            }
        }
        false
    };

    let point_inside_or_boundary = |px: i64, py: i64| -> bool {
        point_on_boundary(px, py) || point_inside(px, py)
    };

    let rect_inside = |x_min: i64, y_min: i64, x_max: i64, y_max: i64| -> bool {
        if !point_inside_or_boundary(x_min, y_min) {
            return false;
        }
        if !point_inside_or_boundary(x_max, y_min) {
            return false;
        }
        if !point_inside_or_boundary(x_min, y_max) {
            return false;
        }
        if !point_inside_or_boundary(x_max, y_max) {
            return false;
        }

        for &(x, seg_y_min, seg_y_max) in &vertical_segments {
            if x_min < x && x < x_max {
                if (seg_y_min < y_min && y_min < seg_y_max)
                    || (seg_y_min < y_max && y_max < seg_y_max)
                {
                    return false;
                }
                if y_min < seg_y_min && seg_y_max < y_max {
                    return false;
                }
            }
        }

        for i in 0..n {
            let (px1, py1) = points[i];
            let (px2, py2) = points[(i + 1) % n];
            if py1 == py2 {
                let seg_x_min = px1.min(px2);
                let seg_x_max = px1.max(px2);
                let y = py1;
                if y_min < y && y < y_max {
                    if (seg_x_min < x_min && x_min < seg_x_max)
                        || (seg_x_min < x_max && x_max < seg_x_max)
                    {
                        return false;
                    }
                    if x_min < seg_x_min && seg_x_max < x_max {
                        return false;
                    }
                }
            }
        }

        true
    };

    let mut max_area = 0i64;

    for i in 0..n {
        for j in (i + 1)..n {
            let (x1, y1) = points[i];
            let (x2, y2) = points[j];

            let x_min = x1.min(x2);
            let x_max = x1.max(x2);
            let y_min = y1.min(y2);
            let y_max = y1.max(y2);

            if rect_inside(x_min, y_min, x_max, y_max) {
                let area = (x_max - x_min + 1) * (y_max - y_min + 1);
                max_area = max_area.max(area);
            }
        }
    }

    max_area
}
