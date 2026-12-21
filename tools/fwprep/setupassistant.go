// SPDX-License-Identifier: GPL-3.0-or-later
// Modified for OpenDroid, 2026-12 (see NOTICE.md).


package main

import (
	"errors"
	"flag"
	"fmt"
	"os"
	"path/filepath"
)

// reopenSetup takes back the claim prepareData makes that the guest's Setup Assistant has
// already run: com.apple.purplebuddy's SetupDone and the rest of the first-boot state it
// writes (data.go), so the next boot goes through the activation screens instead of the Home
// Screen. Nothing else is touched: the apps, the files, the settings stay, and the assistant
// writes the claim itself once it has been gone through, so the boot after that is the Home
// Screen again.
func reopenSetup(root string) error {
	if _, err := os.Lstat(filepath.Join(root, "private/var")); err != nil {
		return fmt.Errorf("not a guest root: %w", err)
	}
	prefs := filepath.Join(root, "private/var/mobile/Library/Preferences")
	// A watch's setup is pairing with a phone (data.go), and the same claim is what stops
	// Carousel from asking for it.
	for _, name := range []string{"com.apple.purplebuddy.plist", "com.apple.nanobuddy.plist"} {
		f := filepath.Join(prefs, name)
		if err := os.Remove(f); err != nil && !os.IsNotExist(err) {
			return err
		}
	}
	fmt.Println("setup assistant: asked again on the next boot")
	return nil
}

func reopenSetupCmd(args []string) error {
	fs := flag.NewFlagSet("reopen-setup", flag.ContinueOnError)
	root := fs.String("root", "", "the guest's root directory")
	if err := fs.Parse(args); err != nil {
		return err
	}
	if *root == "" {
		return errors.New("reopen-setup: no -root")
	}
	return reopenSetup(*root)
}