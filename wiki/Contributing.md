# Contributing to Melody Randomizer

## ⚠️ Critical Notice

**This project is NOT open for public contributions without explicit written permission from the copyright holder.**

---

## Copyright & Ownership

| Attribute | Details |
|-----------|---------|
| **Copyright Holder** | Etemi Joshua Garba |
| **Website** | www.audiophilia.net |
| **Development Period** | 2004–2007 |
| **Current Version** | 1.0 |
| **License** | Proprietary — All rights reserved |

---

## Permission Required For

You **must obtain explicit written permission** before:

- Forking or adopting the codebase
- Submitting pull requests or patches
- Modifying, refactoring, or extending source code
- Distributing modified versions
- Using code in other projects (commercial or non-commercial)
- Creating derivative works
- Reverse engineering or decompilation

---

## How to Request Permission

1. **Contact** the copyright holder via [www.audiophilia.net](http://www.audiophilia.net)
2. **State** your intended use case clearly
3. **Await** written authorization before any work

Unauthorized use may result in legal action.

---

## For Authorized Contributors Only

If you have received explicit written permission, follow these guidelines:

### Development Environment

```bash
# Prerequisites
- Java 8+ (JDK)
- Maven 3.6+
- Git

# Setup
git clone https://github.com/etemigarba/Melody-Randomizer.git
cd Melody-Randomizer
mvn clean install
```

### Code Standards

| Standard | Requirement |
|----------|-------------|
| **Language** | Java 8 compatible |
| **Encoding** | UTF-8 |
| **Line Endings** | LF (Unix) |
| **Style** | Match existing code (no auto-format) |
| **Comments** | Preserve original comment style |

### Commit Convention

```
<type>(<scope>): <subject>

<body>

<footer>
```

**Types**: `feat`, `fix`, `refactor`, `docs`, `test`, `chore`, `perf`

**Example**:
```
feat(audio): add MIDI export capability

- Implement Standard MIDI File writer
- Add Export → MIDI menu item
- Update CLI with --midi flag

Closes #42
```

### Branch Strategy

| Branch | Purpose |
|--------|---------|
| `main` | Stable releases only |
| `develop` | Integration branch (if authorized) |
| `feature/*` | New features |
| `fix/*` | Bug fixes |
| `docs/*` | Documentation only |

### Pull Request Process

1. Create feature branch from `main`
2. Implement changes with tests
3. Update relevant documentation
4. Run full build: `mvn clean verify`
5. Submit PR with:
   - Clear title and description
   - Link to authorization record
   - Test evidence
6. Await maintainer review (copyright holder)

### Testing Requirements

- [ ] All existing tests pass
- [ ] New functionality has tests
- [ ] Manual verification on target platforms
- [ ] Audio playback verified

---

## Reporting Issues (No Permission Needed)

You may report issues via GitHub Issues for:

- **Bug reports** — Include reproduction steps, OS, Java version
- **Documentation corrections** — Typos, clarifications, missing info
- **Feature requests** — Ideas for future versions (require permission to implement)

**Issue Template**:
```markdown
## Description
Clear description of issue

## Steps to Reproduce
1. Step one
2. Step two
3. ...

## Expected vs Actual
- Expected: ...
- Actual: ...

## Environment
- OS: [Windows/macOS/Linux] version
- Java: `java -version` output
- Build: Release / Source / Maven

## Logs/Errors
```
Paste relevant output
```
```

---

## License Reminder

By contributing, you agree that:

- Your contributions are licensed under the same **proprietary terms**
- Copyright is **assigned to Etemi Joshua Garba**
- You have **no ownership claim** on contributed code
- The project remains **closed-source** unless explicitly relicensed

---

## Code of Conduct

All interactions must be:
- **Professional** and respectful
- **Constructive** — focus on code, not people
- **Permission-aware** — respect copyright boundaries

Violations may result in access revocation.

---

## Contact

**Copyright Holder**: Etemi Joshua Garba  
**Website**: www.audiophilia.net  
**Repository**: https://github.com/etemigarba/Melody-Randomizer

---

*Contributing Guidelines — Melody Randomizer 1.0*  
*Copyright © 2005–2007 Etemi Joshua Garba*