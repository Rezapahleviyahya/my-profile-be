-- Seed data mirroring the frontend's mock fixtures
-- (my-profile-fe/src/lib/mocks.ts) so the API serves the same content the FE
-- renders in mock mode. Safe to delete/replace via the admin API later.

-- Profile.
INSERT INTO profile (id, name, headline, bio, email, resume_url) VALUES
('profile',
 'Reza Azizi',
 'Senior Frontend Engineer',
 'I build accessible, performant web applications with a focus on clean architecture and maintainable code. Over the past decade I have led frontend teams, shipped design systems used across multiple products, and mentored engineers. I care about correctness, clarity, and the craft of interface engineering.',
 'reza@example.com',
 'https://example.com/reza-azizi-resume.pdf');

INSERT INTO profile_social (profile_id, position, platform, label, url) VALUES
('profile', 0, 'github', 'GitHub', 'https://github.com/example'),
('profile', 1, 'linkedin', 'LinkedIn', 'https://www.linkedin.com/in/example'),
('profile', 2, 'email', 'Email', 'mailto:reza@example.com');

-- Projects.
INSERT INTO project (id, slug, title, summary, description, featured) VALUES
('p1', 'design-system', 'Enterprise Design System',
 'A component library and design tokens powering a dozen internal products.',
 'Led the creation of a company-wide design system built on React and TypeScript. Delivered 60+ accessible components, a theming layer with light and dark modes, and automated visual regression testing. Adoption reduced UI build time across teams by roughly 40%.',
 TRUE),
('p2', 'analytics-dashboard', 'Realtime Analytics Dashboard',
 'A streaming dashboard visualising millions of events per day.',
 'Built a realtime analytics dashboard using Next.js and WebSockets, rendering high-frequency event streams with virtualised tables and incremental charts. Focused on sub-100ms interaction latency and resilient reconnection handling.',
 TRUE),
('p3', 'cli-toolkit', 'Developer CLI Toolkit',
 'An internal CLI that automates project scaffolding and releases.',
 'Authored a Node.js CLI that scaffolds new services, runs codemods, and manages release workflows. Shipped with interactive prompts, plugin support, and comprehensive test coverage.',
 FALSE);

INSERT INTO project_tag (project_id, position, tag) VALUES
('p1', 0, 'React'), ('p1', 1, 'TypeScript'), ('p1', 2, 'Design Systems'), ('p1', 3, 'Accessibility'),
('p2', 0, 'Next.js'), ('p2', 1, 'WebSockets'), ('p2', 2, 'Data Visualisation'),
('p3', 0, 'Node.js'), ('p3', 1, 'CLI'), ('p3', 2, 'Automation');

INSERT INTO project_link (project_id, position, label, url) VALUES
('p1', 0, 'Case study', 'https://example.com/design-system'),
('p1', 1, 'Source', 'https://github.com/example/design-system'),
('p2', 0, 'Live demo', 'https://example.com/dashboard'),
('p3', 0, 'Source', 'https://github.com/example/cli-toolkit');

-- Experience.
INSERT INTO experience (id, role, company, start_date, end_date, location, description) VALUES
('e1', 'Senior Frontend Engineer', 'Acme Corporation', '2021-03-01', NULL, 'Remote',
 'Lead frontend engineer for the core product, owning architecture and the design system.'),
('e2', 'Frontend Engineer', 'Globex', '2018-06-01', '2021-02-01', 'Berlin, Germany',
 'Built customer-facing features for a high-traffic e-commerce platform.'),
('e3', 'Junior Web Developer', 'Initech', '2016-01-01', '2018-05-01', 'London, UK',
 'Developed and maintained marketing sites and internal tools.');

INSERT INTO experience_highlight (experience_id, position, highlight) VALUES
('e1', 0, 'Drove migration from a legacy SPA to Next.js App Router.'),
('e1', 1, 'Established the testing strategy that lifted coverage from 20% to 85%.'),
('e1', 2, 'Mentored four engineers to mid and senior levels.'),
('e2', 0, 'Implemented a checkout redesign that improved conversion by 12%.'),
('e2', 1, 'Introduced performance budgets and cut bundle size by a third.'),
('e3', 0, 'Delivered a reusable component kit adopted across marketing pages.');

-- Skills.
INSERT INTO skill (id, name, category, level) VALUES
('s1', 'TypeScript', 'Languages', 5),
('s2', 'JavaScript', 'Languages', 5),
('s3', 'HTML & CSS', 'Languages', 5),
('s4', 'React', 'Frameworks', 5),
('s5', 'Next.js', 'Frameworks', 5),
('s6', 'Node.js', 'Frameworks', 4),
('s7', 'Tailwind CSS', 'Styling', 5),
('s8', 'Playwright', 'Testing', 4),
('s9', 'Vitest', 'Testing', 4),
('s10', 'Docker', 'Tooling', 3),
('s11', 'Git', 'Tooling', 5);

-- Blog posts.
INSERT INTO blog_post (id, slug, title, excerpt, content_html, published_at) VALUES
('b1', 'server-components-in-practice', 'Server Components in Practice',
 'What changed in how I structure data fetching after adopting React Server Components.',
 '<p>React Server Components shift where data fetching happens. Instead of fetching in the browser after hydration, components fetch on the server and send rendered markup.</p><h2>The mental model</h2><p>Treat the server as the default and reach for client components only when you need interactivity. This keeps bundles small and data access close to the source.</p><p>In practice, I centralise all data access in a single fetch layer and validate responses at the boundary.</p>',
 '2024-09-12T09:00:00.000Z'),
('b2', 'formal-design-systems', 'Keeping a Design System Formal and Calm',
 'Restraint, consistent spacing, and a limited palette do more than flourish.',
 '<p>A formal interface earns trust through consistency. A small set of tokens for colour, spacing, and type covers most of the work.</p><h2>Less motion, more clarity</h2><p>Heavy animation distracts. Subtle transitions on theme and hover are enough for a professional feel.</p>',
 '2024-06-03T09:00:00.000Z');

INSERT INTO blog_post_tag (post_id, position, tag) VALUES
('b1', 0, 'React'), ('b1', 1, 'Architecture'),
('b2', 0, 'Design'), ('b2', 1, 'CSS');
